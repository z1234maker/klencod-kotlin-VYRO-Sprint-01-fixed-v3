import { Injectable, NotFoundException } from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';

@Injectable()
export class UsersService {
  constructor(private prisma: PrismaService) {}

  async getMe(userId: string) {
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      select: {
        id: true, email: true, username: true, status: true, createdAt: true,
        profile: { select: { displayName: true, bio: true, avatarUrl: true, isPrivate: true } },
      },
    });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }
}
