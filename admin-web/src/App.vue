<template>
  <router-view v-slot="{ Component }">
    <transition name="fade" mode="out-in">
      <component :is="Component" />
    </transition>
  </router-view>
</template>

<script setup lang="ts">
</script>
<style>
/* 全局过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 页面加载动画 */
@keyframes pageLoad {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-load-animation {
  animation: pageLoad 0.5s ease-out;
}

/* 全局滚动条美化 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: var(--slate-100);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: var(--slate-300);
  border-radius: 4px;
  transition: all 0.25s ease;
}

::-webkit-scrollbar-thumb:hover {
  background: var(--slate-400);
}

/* 选中文字样式 */
::selection {
  background: var(--primary-200);
  color: var(--primary-900);
}

/* 全局链接样式 */
a {
  color: var(--color-primary);
  text-decoration: none;
  transition: color 0.25s ease;
}

a:hover {
  color: var(--color-primary-hover);
}

/* 全局按钮基础样式 */
button {
  font-family: inherit;
}

/* 全局输入框聚焦样式 */
input:focus,
textarea:focus {
  outline: none;
}

/* 全局图片样式 */
img {
  max-width: 100%;
  height: auto;
}

/* 全局表格样式优化 */
table {
  border-collapse: collapse;
  width: 100%;
}

/* 全局列表样式 */
ul, ol {
  list-style: none;
}

/* 全局表单元素样式 */
input, button, textarea, select {
  font-family: inherit;
  font-size: inherit;
}

/* 全局禁用状态样式 */
[disabled] {
  cursor: not-allowed;
  opacity: 0.6;
}

/* 全局焦点样式 */
:focus-visible {
  outline: 2px solid var(--color-primary);
  outline-offset: 2px;
}

/* 全局打印样式 */
@media print {
  .no-print {
    display: none !important;
  }
}
</style>
