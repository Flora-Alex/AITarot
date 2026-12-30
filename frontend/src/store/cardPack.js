import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { cardPacks } from '../data/cardPacks'
import { tarotCardsList } from '../data/tarotCards'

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

// 22 张牌面和牌背都齐了的牌包才显示，所以用到时每张牌都有图
const packs = cardPacks
  .map(pack => {
    const { back, ...faces } = images[pack.id] ?? {}
    return { ...pack, back, faces }
  })
  .filter(pack => pack.back && tarotCardsList.every(card => pack.faces[card.id]))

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
  // 只有自己选过才记下来；没选过的，或者选过的那套已经没有了，用清单里的第一套
  const selectedId = ref(load())
  const current = computed(() => packs.find(pack => pack.id === selectedId.value) ?? packs[0])

  const select = (id) => {
    selectedId.value = id
    save(id)
  }

  return { packs, current, select }
})
