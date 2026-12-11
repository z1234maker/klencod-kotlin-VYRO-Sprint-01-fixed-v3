import { IsEmail, IsString, Length, Matches, MaxLength, MinLength } from 'class-validator';
import { MaxBytes } from '../../common/max-bytes.validator';

export class RegisterDto {
  @IsEmail()
  @MaxLength(320)
  email!: string;

  @IsString()
  @Length(3, 30)
  @Matches(/^[a-zA-Z0-9_.]+$/, { message: 'username may contain letters, numbers, underscore and dot only' })
  username!: string;

  @IsString()
  @MinLength(12)
  @MaxBytes(72)
  password!: string;

  @IsString()
  @Length(1, 80)
  displayName!: string;
}
