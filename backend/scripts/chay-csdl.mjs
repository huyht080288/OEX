// Chạy PostgreSQL trên máy mà không cần Docker (dùng thư viện embedded-postgres có sẵn).
// Cách dùng: node scripts/chay-csdl.mjs   (giữ cửa sổ này mở, bấm Ctrl+C để dừng)
// Thông số giống docker-compose.yml: cổng 5005, database/user/mật khẩu đều là "oex".
import { existsSync } from 'fs';
import { fileURLToPath } from 'url';
import EmbeddedPostgres from 'embedded-postgres';

const thuMuc = fileURLToPath(new URL('../tmp/pgdata-dev', import.meta.url));

const pg = new EmbeddedPostgres({
  databaseDir: thuMuc,
  user: 'oex',
  password: 'oex',
  port: 5005,
  persistent: true,
  initdbFlags: ['--encoding=UTF8', '--locale=C'], // UTF8 để lưu được tiếng Việt
});

const lanDau = !existsSync(thuMuc + '/PG_VERSION');
if (lanDau) await pg.initialise();
await pg.start();
if (lanDau) await pg.createDatabase('oex');
console.log('PostgreSQL đang chạy ở cổng 5005. Bấm Ctrl+C để dừng.');

process.on('SIGINT', async () => {
  await pg.stop();
  process.exit(0);
});
