// 牌包清单，按这个顺序显示，默认用第一套；图没齐的先不显示。
// 图放在 assets/card-packs/<id>/ 里，文件名是牌的 id（见 tarotCards.js），牌背叫 back。
// ratio 是图的高除以宽；titled 表示图里已经带了牌名，页面就不再重复写。
export const cardPacks = [
  {
    id: 'nouveau',
    name: '新艺术',
    intro: '罂粟花框，象牙色纸底，像十九世纪末的石版画',
    ratio: 3 / 2,
    titled: false
  },
  {
    id: 'starline',
    name: '星夜金线',
    intro: '深夜蓝的底，用金线一笔笔勾出来',
    ratio: 520 / 300,
    titled: true
  },
  {
    id: 'chibi',
    name: 'Q 版',
    intro: '大头小人配奶油色牌框，轻松可爱',
    ratio: 520 / 300,
    titled: true
  },
  {
    id: 'woodcut',
    name: '木刻版画',
    intro: '刀刻的黑线，朱红、靛蓝、土黄三色套印',
    ratio: 520 / 300,
    titled: true
  },
  {
    id: 'stained-glass',
    name: '彩色玻璃',
    intro: '铅线拼起的彩色玻璃，像教堂的花窗',
    ratio: 3 / 2,
    titled: false
  }
]
