// Minimal bot for the 1.12.2 Forge behavior cell: keeps a real player connection
// open (so chunks tick and the server-side probe can run near the player).
const mineflayer = require('mineflayer');

const bot = mineflayer.createBot({
  host: '127.0.0.1',
  port: 25565,
  username: 'AMSProbeBot',
  version: '1.12.2',
});

const timeout = setTimeout(() => {
  console.log('AMS_BOT_TIMEOUT');
  bot.quit();
  process.exit(0);
}, 120000);

bot.on('spawn', () => console.log('AMS_BOT_SPAWNED'));
bot.on('error', (err) => {
  console.error('AMS_BOT_ERROR', err && err.message ? err.message : err);
  clearTimeout(timeout);
  process.exit(1);
});
bot.on('end', () => {
  clearTimeout(timeout);
  process.exit(0);
});
