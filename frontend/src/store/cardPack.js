import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { cardPacks } from '../data/cardPacks'
import { tarotCardsList } from '../data/tarotCards'
import plainBack from '../assets/card-back.svg'

const STORAGE_KEY = 'aitarot-card-pack'

// 文件夹里有哪些图，由 Vite 自己找；这里只拿到网址，用到时才下载
const files = import.meta.glob('../assets/card-packs/*/*.{svg,webp,jpg,png}', {
  eager: true,
  query: '?url',
  import: 'default'
})
const images = {}
for (const [path, url] of Object.entries(files)) {
  const [pack, file] = path.split('/').slice(-2)
  images[pack] ??= {}
  images[pack][file.replace(/\.\w+$/, '')] = url
}

// 没有图的兜底：只写牌名和正逆位
const textPack = {
  id: 'text',
  name: '文字版',
  intro: '只写牌名和正逆位，简单清楚',
  ratio: 3 / 2,
  titled: true,
  back: plainBack,
  faces: {}
}

// 一张图都没有的牌包先不显示
const packs = cardPacks.filter(pack => images[pack.id]).map(pack => {
  const { back, ...faces } = images[pack.id]
  return {
    ...pack,
    back: back ?? plainBack,
    faces,
    missing: tarotCardsList.filter(card => !faces[card.id]).length,
    complete: Boolean(back) && tarotCardsList.every(card => faces[card.id])
  }
})
const defaultPack = packs.find(pack => pack.complete) ?? textPack
packs.push(textPack)

// 浏览器禁用了存储时，读写都会抛错，这时只在本次打开期间有效
function load() {
  try {
    return localStorage.getItem(STORAGE_KEY)
  } catch {
    return null
  }
}

function save(id) {
  try {
    localStorage.setItem(STORAGE_KEY, id)
  } catch {
    // 记不住就算了
  }
}

export const useCardPackStore = defineStore('cardPack', () => {
  // 只有自己选过才记下来；没选过的，以后有新画全的牌包时会自动换成默认的那套
  const selectedId = ref(load())
  const current = computed(() => packs.find(pack => pack.id === selectedId.value) ?? defaultPack)

  const select = (id) => {
    selectedId.value = id
    save(id)
  }

  return { packs, current, select }
})
