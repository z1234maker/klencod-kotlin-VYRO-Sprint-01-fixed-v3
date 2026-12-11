import { ConflictException, Injectable, UnauthorizedException } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { JwtService } from '@nestjs/jwt';
import * as bcrypt from 'bcrypt';
import { PrismaService } from '../prisma/prisma.service';
import { RegisterDto } from './dto/register.dto';
import { LoginDto } from './dto/login.dto';

const BCRYPT_COST = 12;

@Injectable()
export class AuthService {
  // Used to keep login timing similar whether or not the email exists.
  private readonly dummyHash = bcrypt.hashSync('vyro-timing-placeholder', BCRYPT_COST);

  constructor(
    private prisma: PrismaService,
    private jwt: JwtService,
    private config: ConfigService,
  ) {}

  async register(dto: RegisterDto) {
    const email = dto.email.trim().toLowerCase();
    const username = dto.username.trim().toLowerCase();
    const conflict = () => new ConflictException('Email or username is already in use');

    const existing = await this.prisma.user.findFirst({
      where: { OR: [{ email }, { username }] },
      select: { id: true },
    });
    if (existing) throw conflict();

    const passwordHash = await bcrypt.hash(dto.password, BCRYPT_COST);
    try {
      const user = await this.prisma.user.create({
        data: {
          email,
          username,
          passwordHash,
          profile: { create: { displayName: dto.displayName.trim() } },
        },
        select: { id: true, email: true, username: true, createdAt: true },
      });
      return { user, ...(await this.issueToken(user.id, user.email)) };
    } catch (e) {
      // Two simultaneous registrations can pass the check above; the DB unique index decides.
      if ((e as { code?: string })?.code === 'P2002') throw conflict();
      throw e;
    }
  }

  async login(dto: LoginDto) {
    const email = dto.email.trim().toLowerCase();
    const user = await this.prisma.user.findUnique({ where: { email } });

    const valid = await bcrypt.compare(dto.password, user?.passwordHash ?? this.dummyHash);
    if (!user || !valid || user.status !== 'ACTIVE') throw new UnauthorizedException('Invalid credentials');

    return {
      user: { id: user.id, email: user.email, username: user.username },
      ...(await this.issueToken(user.id, user.email)),
    };
  }

  private async issueToken(userId: string, email: string) {
    const accessToken = await this.jwt.signAsync({ sub: userId, email });
    return {
      accessToken,
      tokenType: 'Bearer',
      expiresIn: this.config.get<string>('JWT_ACCESS_TTL', '15m'),
    };
  }
}
