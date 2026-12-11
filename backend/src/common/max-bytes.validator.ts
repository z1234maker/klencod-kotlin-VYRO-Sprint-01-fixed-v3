import { registerDecorator, ValidationOptions } from 'class-validator';

/** bcrypt only uses the first 72 BYTES of a password (not characters), so validate bytes. */
export function MaxBytes(max: number, options?: ValidationOptions) {
  return (object: object, propertyName: string) =>
    registerDecorator({
      name: 'maxBytes',
      target: object.constructor,
      propertyName,
      options: { message: `${propertyName} must not exceed ${max} bytes (UTF-8)`, ...options },
      validator: {
        validate: (value: unknown) => typeof value === 'string' && Buffer.byteLength(value, 'utf8') <= max,
      },
    });
}
