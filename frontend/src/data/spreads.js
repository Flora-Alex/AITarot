// 牌阵清单，按这个顺序显示。页面上的张数、摆法和名字都从这里取，加牌阵时在这里加一项，
// 后端的 SpreadPositionMeanings 和 PromptTemplates 也要各加一份；id、张数和位置的顺序两边必须一致。
//
// positions 的顺序就是抽牌的顺序。x、y 是牌位在牌阵里的列和行，从 0 开始，可以用小数。
// options 只有要用户先写下两个选择的牌阵才有：A、B 两段字放在牌阵里的哪一格。
const definitions = [
  {
    id: 'single',
    name: '单张主题',
    subtitle: '就这件事，现在最值得留心什么',
    description: '只抽一张，讲清一个重点，再给你一件马上能做的小事。',
    positions: [
      { name: '主题', hint: '眼下最值得留心的一点', x: 0, y: 0 }
    ]
  },
  {
    id: 'three-card',
    name: '三张牌 · 时间之流',
    subtitle: '一件有来龙去脉的事',
    description: '看过去留下了什么，现在走到哪一步，照这样下去会往哪走。',
    positions: [
      { name: '过去', hint: '事情的起源和背景', x: 0, y: 0 },
      { name: '现在', hint: '当前的状况和能量', x: 1, y: 0 },
      { name: '未来', hint: '照现在这样下去的趋势', x: 2, y: 0 }
    ]
  },
  {
    id: 'situation-obstacle-advice',
    name: '三张牌 · 现状、阻碍、建议',
    subtitle: '事情卡在哪，先做什么',
    description: '找出挡路的那一处，再说怎么处理。只谈做法，不预测结果。',
    positions: [
      { name: '现状', hint: '事情现在是什么样', x: 0, y: 0 },
      { name: '阻碍', hint: '是什么把它卡住了', x: 1, y: 0 },
      { name: '建议', hint: '先做什么来处理这个阻碍', x: 2, y: 0 }
    ]
  },
  {
    id: 'two-choice',
    name: '二选一',
    subtitle: '两条路怎么比',
    description: '把 A 和 B 的近期、长远分开看，再放在一起比。它帮你看清各自的代价，不替你选。',
    positions: [
      { name: '当前处境', hint: '你现在站在哪里，带着什么条件做选择', x: 1, y: 2 },
      { name: 'A 的近期', hint: '选 A，近期会是什么样', x: 0.5, y: 1 },
      { name: 'A 的长远', hint: '选 A，长远会走向哪里', x: 0, y: 0 },
      { name: 'B 的近期', hint: '选 B，近期会是什么样', x: 1.5, y: 1 },
      { name: 'B 的长远', hint: '选 B，长远会走向哪里', x: 2, y: 0 }
    ],
    options: { A: { x: 0, y: 2 }, B: { x: 2, y: 2 } }
  },
  {
    id: 'love-cross',
    name: '爱情大十字',
    subtitle: '已经有来往的一段关系',
    description: '看你的心情、对方的态度和外面的影响，以及照现在这样下去的走向。它看不出陌生人的心思。',
    positions: [
      { name: '自己的心情', hint: '你在这段关系中的感受和想法', x: 0, y: 1 },
      { name: '对方的态度', hint: '从你们的来往里看到的对方的态度', x: 2, y: 1 },
      { name: '彼此现在的状况', hint: '你们关系目前的实际状态', x: 1, y: 0 },
      { name: '周遭的环境', hint: '身边的人和事对这段关系的影响', x: 1, y: 1 },
      { name: '关系的结果', hint: '照现在这样下去的趋势', x: 1, y: 2 }
    ]
  }
]

export const spreads = definitions.map(spread => ({
  ...spread,
  cardCount: spread.positions.length,
  cols: Math.max(...spread.positions.map(p => p.x)) + 1,
  rows: Math.max(...spread.positions.map(p => p.y)) + 1
}))

// 没有选过牌阵时用的
export const defaultSpread = spreads.find(spread => spread.id === 'three-card')
