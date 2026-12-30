// 把画好的一套牌面放进项目。在 frontend 文件夹里运行：
//   node scripts/import-card-pack.mjs <牌包 id> <画好的文件夹>
// 只复制文件名对得上的图，其他文件不管；同一张有几种格式时，按下面的顺序取一种。
import { copyFileSync, existsSync, mkdirSync, rmSync, statSync } from 'node:fs'
import { join } from 'node:path'
import { fileURLToPath } from 'node:url'
import { cardPacks } from '../src/data/cardPacks.js'
import { tarotCardsList } from '../src/data/tarotCards.js'

const FORMATS = ['svg', 'webp', 'jpg', 'png']

const [packId, source] = process.argv.slice(2)
if (!/^[a-z0-9-]+$/.test(packId ?? '') || !source || !existsSync(source)) {
  console.error('用法：node scripts/import-card-pack.mjs <牌包 id（小写字母、数字、连字符）> <画好的文件夹>')
  process.exit(1)
}

const target = fileURLToPath(new URL(`../src/assets/card-packs/${packId}`, import.meta.url))
mkdirSync(target, { recursive: true })

const missing = []
let bytes = 0
for (const name of ['back', ...tarotCardsList.map(card => card.id)]) {
  const format = FORMATS.find(f => existsSync(join(source, `${name}.${f}`)))
  if (!format) {
    // 这次没带来的，以前放进来过就还留着
    if (!FORMATS.some(f => existsSync(join(target, `${name}.${f}`)))) missing.push(name)
    continue
  }
  // 换了格式时，删掉旧的那张
  for (const f of FORMATS) rmSync(join(target, `${name}.${f}`), { force: true })
  copyFileSync(join(source, `${name}.${format}`), join(target, `${name}.${format}`))
  bytes += statSync(join(target, `${name}.${format}`)).size
}

console.log(`${packId}：这次复制了 ${(bytes / 1024 / 1024).toFixed(1)} MB`)
console.log(missing.length ? `还缺 ${missing.length} 张：${missing.join('、')}` : '23 张齐了')
if (!cardPacks.some(pack => pack.id === packId)) {
  console.log(`清单里还没有 ${packId}，在 src/data/cardPacks.js 里加一项才会显示`)
}
