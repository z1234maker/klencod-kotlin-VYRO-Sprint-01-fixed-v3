import { ValidationPipe } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { NestFactory } from '@nestjs/core';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import helmet from 'helmet';
import { AppModule } from './app.module';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);
  const config = app.get(ConfigService);

  app.use(helmet());
  const origins = config.get<string>('CORS_ORIGIN', '*').split(',').map((o) => o.trim()).filter(Boolean);
  if (config.get('NODE_ENV') === 'production' && origins.includes('*')) {
    throw new Error('CORS_ORIGIN must list explicit origins in production');
  }
  app.enableCors({ origin: origins.includes('*') ? '*' : origins });
  app.setGlobalPrefix(config.get<string>('API_PREFIX', 'api/v1'));
  app.useGlobalPipes(new ValidationPipe({
    whitelist: true,
    forbidNonWhitelisted: true,
    transform: true,
  }));

  const swaggerConfig = new DocumentBuilder()
    .setTitle('VYRO API')
    .setDescription('VYRO social platform API — Sprint 01')
    .setVersion('0.1.0')
    .addBearerAuth()
    .build();

  SwaggerModule.setup('docs', app, SwaggerModule.createDocument(app, swaggerConfig));
  await app.listen(config.get<number>('PORT', 3000), '0.0.0.0');
}
bootstrap();
