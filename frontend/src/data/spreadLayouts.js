// 每个牌阵的牌位：挑牌的张数、摆放的位置和名字都从这里取，加牌阵时在这里加一组。
// alias 是牌阵的通用叫法，可以不写；positions 的顺序就是抽牌的顺序。
// x、y 是牌位在牌阵里的列和行，从 0 开始，可以用小数。
export const spreadLayouts = {
  'three-card': {
    alias: '时间之流',
    positions: [
      { name: '过去', hint: '事情的起源和背景', x: 0, y: 0 },
      { name: '现在', hint: '当前的状况和能量', x: 1, y: 0 },
      { name: '未来', hint: '趋势和可能性', x: 2, y: 0 }
    ]
  },
  'love-cross': {
    positions: [
      { name: '自己的心情', hint: '你在这段关系中的感受和想法', x: 0, y: 1 },
      { name: '对方的态度', hint: '对方对这段关系的看法和态度', x: 2, y: 1 },
      { name: '彼此现在的状况', hint: '你们关系目前的实际状态', x: 1, y: 0 },
      { name: '周遭的环境', hint: '身边的人和事对这段关系的影响', x: 1, y: 1 },
      { name: '关系的结果', hint: '关系的发展趋势和可能的结局', x: 1, y: 2 }
    ]
  }
}
