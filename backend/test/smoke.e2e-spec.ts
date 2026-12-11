process.env.JWT_ACCESS_SECRET ??= 'test_secret_test_secret_test_secret_32b';
import { Test } from '@nestjs/testing';
import { ValidationPipe } from '@nestjs/common';
import request from 'supertest';
import { AppModule } from '../src/app.module';
import { PrismaService } from '../src/prisma/prisma.service';

const users: any[] = [];
const mock = {
  onModuleInit: async () => {}, onModuleDestroy: async () => {},
  user: {
    findFirst: async ({ where }: any) => users.find(u => where.OR.some((c: any) => (c.email && c.email === u.email) || (c.username && c.username === u.username))) ?? null,
    findUnique: async ({ where }: any) => users.find(u => (where.email && u.email === where.email) || (where.id && u.id === where.id)) ?? null,
    create: async ({ data }: any) => { const u = { id: 'u'+users.length, status: 'ACTIVE', createdAt: new Date(), email: data.email, username: data.username, passwordHash: data.passwordHash, profile: { displayName: data.profile.create.displayName, bio: null, avatarUrl: null, isPrivate: false } }; users.push(u); return u; },
  },
};
let raceMode = false;
const origCreate = mock.user.create;
mock.user.create = async (a: any) => {
  if (raceMode) throw Object.assign(new Error('Unique constraint failed'), { code: 'P2002' });
  return origCreate(a);
};
const origFindFirst = mock.user.findFirst;
mock.user.findFirst = async (a: any) => (raceMode ? null : origFindFirst(a));

describe('smoke', () => {
  let app: any;
  beforeAll(async () => {
    const m = await Test.createTestingModule({ imports: [AppModule] }).overrideProvider(PrismaService).useValue(mock).compile();
    app = m.createNestApplication();
    app.setGlobalPrefix('api/v1');
    app.useGlobalPipes(new ValidationPipe({ whitelist: true, forbidNonWhitelisted: true, transform: true }));
    await app.init();
  });
  afterAll(() => app.close());
  const body = { email: 'Dev@Example.com', username: 'devuser', password: 'ChangeMe_123456', displayName: 'VYRO Developer' };
  it('health', async () => { const r = await request(app.getHttpServer()).get('/api/v1/health'); expect(r.status).toBe(200); expect(r.body.status).toBe('ok'); });
  it('register', async () => { const r = await request(app.getHttpServer()).post('/api/v1/auth/register').send(body); expect(r.status).toBe(201); expect(r.body.accessToken).toBeDefined(); });
  it('duplicate -> 409', async () => { const r = await request(app.getHttpServer()).post('/api/v1/auth/register').send(body); expect(r.status).toBe(409); });
  it('weak password -> 400', async () => { const r = await request(app.getHttpServer()).post('/api/v1/auth/register').send({ ...body, password: 'short' }); expect(r.status).toBe(400); });
  it('arabic password over 72 bytes -> 400', async () => {
    const r = await request(app.getHttpServer()).post('/api/v1/auth/register').send({ ...body, email: 'a@b.com', username: 'arabic1', password: 'ك'.repeat(40) });
    expect(r.status).toBe(400);
  });
  it('concurrent duplicate (P2002) -> 409 not 500', async () => {
    raceMode = true;
    const r = await request(app.getHttpServer()).post('/api/v1/auth/register').send({ ...body, email: 'race@b.com', username: 'racer' });
    raceMode = false;
    expect(r.status).toBe(409);
  });
  it('login + me', async () => {
    const l = await request(app.getHttpServer()).post('/api/v1/auth/login').send({ email: 'dev@example.com', password: 'ChangeMe_123456' });
    expect(l.status).toBe(201);
    const me = await request(app.getHttpServer()).get('/api/v1/users/me').set('Authorization', 'Bearer ' + l.body.accessToken);
    expect(me.status).toBe(200); expect(me.body.username).toBe('devuser');
    const bad = await request(app.getHttpServer()).post('/api/v1/auth/login').send({ email: 'dev@example.com', password: 'wrongpassword12' });
    expect(bad.status).toBe(401);
    expect((await request(app.getHttpServer()).get('/api/v1/users/me')).status).toBe(401);
  });
});
