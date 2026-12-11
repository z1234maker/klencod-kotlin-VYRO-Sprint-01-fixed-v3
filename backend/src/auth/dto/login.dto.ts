import { IsEmail, IsString } from 'class-validator';
import { MaxBytes } from '../../common/max-bytes.validator';

export class LoginDto {
  @IsEmail()
  email!: string;

  @IsString()
  @MaxBytes(72)
  password!: string;
}
