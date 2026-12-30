<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

:root {
  /* 午夜色系 */
  --midnight-deep: #080b16;
  --midnight: #0d1020;
  --midnight-light: #151929;
  --midnight-surface: #1a1f35;
  --midnight-border: #252b45;

  /* 金色系 */
  --gold: #d4a853;
  --gold-light: #e8c97a;
  --gold-dim: #b8924a;
  --gold-glow: rgba(212, 168, 83, 0.15);

  /* 羊皮纸色系 */
  --parchment: #f5e6c8;
  --parchment-dark: #c9b896;

  /* 强调色 */
  --accent-purple: #8b5cf6;
  --accent-rose: #e879a8;
  --accent-blue: #60a5fa;
  --accent-emerald: #34d399;

  /* 文字 */
  --text-primary: #e8dfd0;
  --text-secondary: rgba(232, 223, 208, 0.78);
  --text-muted: rgba(232, 223, 208, 0.6);

  /* 字体 */
  --font-display: 'Cinzel', 'Noto Serif SC', serif;
  --font-body: 'Noto Serif SC', 'Songti SC', 'STSong', Georgia, serif;
  --font-sans: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;

  /* 大屏上内容区最宽到这里，再宽就两边留空 */
  --page-w: 88rem;
}

/* 窗口又宽又高时，字和用 rem 写的尺寸一起放大：1857×1046 是 18px，2560×1440 是 24px。
   宽不到 1650px 时一直是浏览器自己的字号，手机和平板不受影响 */
html {
  font-size: clamp(100%, min(0.97vw, 1.72vh), 150%);
}

body {
  font-family: var(--font-body);
  background: var(--midnight-deep);
  min-height: 100vh;
  color: var(--text-primary);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

#app {
  min-height: 100vh;
}

/* 键盘焦点：全站统一用金色 */
:focus-visible {
  outline: 2px solid var(--gold-light);
  outline-offset: 3px;
}

/* 自定义滚动条 */
::-webkit-scrollbar {
  width: 5px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: var(--midnight-border);
  border-radius: 10px;
}

::-webkit-scrollbar-thumb:hover {
  background: var(--gold-dim);
}

/* 选中文本颜色 */
::selection {
  background: rgba(212, 168, 83, 0.3);
  color: var(--parchment);
}
</style>
