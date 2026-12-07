<template>
  <transition name="cmd-loading-fade">
    <div v-if="visible" class="cmd-loading-mask">
      <div class="cmd-loading-content">
        <div class="cmd-loading-spinner">
          <svg viewBox="0 0 120 120" class="cmd-loading-svg">
            <defs>
              <linearGradient id="cmd-gradient-1" x1="0%" y1="0%" x2="100%" y2="0%">
                <stop offset="0%" style="stop-color:#2467ec;stop-opacity:1" />
                <stop offset="50%" style="stop-color:#409eff;stop-opacity:1" />
                <stop offset="100%" style="stop-color:#2467ec;stop-opacity:1" />
              </linearGradient>
              <linearGradient id="cmd-gradient-2" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#67c23a;stop-opacity:1" />
                <stop offset="100%" style="stop-color:#2467ec;stop-opacity:1" />
              </linearGradient>
            </defs>
            
            <circle cx="60" cy="60" r="52" fill="none" stroke="#e8eaf0" stroke-width="2"/>
            <circle cx="60" cy="60" r="52" fill="none" stroke="url(#cmd-gradient-1)" stroke-width="3" 
                    stroke-linecap="round" stroke-dasharray="80 250"
                    class="cmd-outer-ring"/>
            
            <circle cx="60" cy="60" r="38" fill="none" stroke="#e8eaf0" stroke-width="2"/>
            <circle cx="60" cy="60" r="38" fill="none" stroke="url(#cmd-gradient-2)" stroke-width="3" 
                    stroke-linecap="round" stroke-dasharray="60 180"
                    class="cmd-inner-ring"/>
            
            <circle cx="60" cy="60" r="4" fill="#2467ec" class="cmd-center-dot"/>
          </svg>
        </div>
        
        <div class="cmd-brand-text">
          <span class="cmd-letter cmd-c">C</span>
          <span class="cmd-letter cmd-m">m</span>
          <span class="cmd-letter cmd-d">d</span>
          <span class="cmd-admin">Admin</span>
        </div>
        
        <div class="cmd-loading-dots">
          <span></span>
          <span></span>
          <span></span>
        </div>
        
        <div class="cmd-loading-slogan">开源后台管理系统</div>
      </div>
    </div>
  </transition>
</template>

<script setup lang="ts">
defineProps<{
  visible: boolean
}>()
</script>

<style scoped>
/* 过渡效果 */
.cmd-loading-fade-enter-active,
.cmd-loading-fade-leave-active {
  transition: all 0.3s ease;
}

.cmd-loading-fade-enter-from,
.cmd-loading-fade-leave-to {
  opacity: 0;
}

.cmd-loading-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.6);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 深色模式 */
:global(html.dark) .cmd-loading-mask {
  background: rgba(20, 20, 20, 0.5);
}

.cmd-loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

.cmd-loading-spinner {
  width: 80px;
  height: 80px;
}

.cmd-loading-svg {
  width: 100%;
  height: 100%;
  animation: cmd-rotate 3s linear infinite;
}

.cmd-outer-ring {
  transform-origin: center;
  animation: cmd-spin 2s ease-in-out infinite;
}

.cmd-inner-ring {
  transform-origin: center;
  animation: cmd-spin-reverse 1.5s ease-in-out infinite;
}

.cmd-center-dot {
  animation: cmd-pulse 1.5s ease-in-out infinite;
}

@keyframes cmd-rotate {
  100% { transform: rotate(360deg); }
}

@keyframes cmd-spin {
  0% { stroke-dashoffset: 0; transform: rotate(0deg); }
  50% { stroke-dashoffset: -100; transform: rotate(180deg); }
  100% { stroke-dashoffset: -330; transform: rotate(360deg); }
}

@keyframes cmd-spin-reverse {
  0% { stroke-dashoffset: 0; transform: rotate(360deg); }
  50% { stroke-dashoffset: 80; transform: rotate(180deg); }
  100% { stroke-dashoffset: 240; transform: rotate(0deg); }
}

@keyframes cmd-pulse {
  0%, 100% { r: 4; opacity: 1; }
  50% { r: 6; opacity: 0.7; }
}

.cmd-brand-text {
  display: flex;
  align-items: baseline;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  font-weight: 700;
  font-size: 28px;
  letter-spacing: -0.5px;
}

.cmd-letter {
  display: inline-block;
  animation: cmd-bounce 1.2s ease-in-out infinite;
}

.cmd-c {
  color: #2467ec;
  animation-delay: 0s;
}

.cmd-m {
  color: #409eff;
  animation-delay: 0.1s;
}

.cmd-d {
  color: #67c23a;
  animation-delay: 0.2s;
}

.cmd-admin {
  color: #606266;
  font-weight: 500;
  margin-left: 2px;
  font-size: 26px;
}

@keyframes cmd-bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}

.cmd-loading-dots {
  display: flex;
  gap: 8px;
  margin-top: 4px;
}

.cmd-loading-dots span {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2467ec, #409eff);
  animation: cmd-dot-pulse 1.4s ease-in-out infinite;
}

.cmd-loading-dots span:nth-child(1) { animation-delay: 0s; }
.cmd-loading-dots span:nth-child(2) { animation-delay: 0.2s; }
.cmd-loading-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes cmd-dot-pulse {
  0%, 100% { transform: scale(1); opacity: 0.4; }
  50% { transform: scale(1.3); opacity: 1; }
}

.cmd-loading-slogan {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
  font-weight: 400;
  letter-spacing: 2px;
}

/* 深色模式 */
:global(html.dark) .cmd-loading-mask {
  background: rgba(20, 20, 20, 0.5);
}

:global(html.dark) .cmd-admin {
  color: #a0a0a0;
}

:global(html.dark) .cmd-loading-slogan {
  color: #606266;
}

:global(html.dark) .cmd-loading-dots span {
  background: linear-gradient(135deg, #409eff, #67c23a);
}
</style>
