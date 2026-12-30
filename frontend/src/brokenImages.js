// 图加载失败时藏起来，不露出裂图；之后加载好了再显示
export function hideBrokenImages() {
  for (const type of ['error', 'load']) {
    document.addEventListener(type, ({ target }) => {
      if (target.tagName === 'IMG') target.hidden = type === 'error'
    }, true)
  }
  window.addEventListener('online', reloadBrokenImages)
}

// 把藏起来的图重新取一次，还是取不到就继续藏着，等下次再叫。
// 浏览器自己不会重取失败的图，网址不变也要再赋值一次才会取
export function reloadBrokenImages() {
  for (const img of document.querySelectorAll('img[hidden]')) img.src = img.src
}
