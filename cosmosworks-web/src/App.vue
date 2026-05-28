<template>
  <div class="app-container">
    <!-- 科幻背景 -->
    <div class="cyber-background"></div>
    <div class="cyber-scanlines"></div>

    <!-- 粒子效果容器 -->
    <canvas ref="particlesCanvas" class="particles-canvas"></canvas>

    <!-- 主内容 -->
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const particlesCanvas = ref(null)
let animationId = null

// 粒子效果
const initParticles = () => {
  const canvas = particlesCanvas.value
  if (!canvas) return

  const ctx = canvas.getContext('2d')
  canvas.width = window.innerWidth
  canvas.height = window.innerHeight

  const particles = []
  const particleCount = 80
  const connectionDistance = 150
  const primaryColor = { r: 0, g: 240, b: 255 }
  const secondaryColor = { r: 255, g: 0, b: 255 }

  // 创建粒子
  for (let i = 0; i < particleCount; i++) {
    particles.push({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      vx: (Math.random() - 0.5) * 0.5,
      vy: (Math.random() - 0.5) * 0.5,
      radius: Math.random() * 2 + 1,
      color: Math.random() > 0.5 ? primaryColor : secondaryColor,
      pulse: Math.random() * Math.PI * 2
    })
  }

  // 绘制连接线
  const drawLine = (p1, p2) => {
    const dx = p1.x - p2.x
    const dy = p1.y - p2.y
    const distance = Math.sqrt(dx * dx + dy * dy)

    if (distance < connectionDistance) {
      const opacity = 1 - distance / connectionDistance
      ctx.beginPath()
      ctx.strokeStyle = `rgba(0, 240, 255, ${opacity * 0.3})`
      ctx.lineWidth = 1
      ctx.moveTo(p1.x, p1.y)
      ctx.lineTo(p2.x, p2.y)
      ctx.stroke()
    }
  }

  // 动画循环
  const animate = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    particles.forEach((p, i) => {
      // 更新位置
      p.x += p.vx
      p.y += p.vy
      p.pulse += 0.02

      // 边界检测
      if (p.x < 0 || p.x > canvas.width) p.vx *= -1
      if (p.y < 0 || p.y > canvas.height) p.vy *= -1

      // 绘制粒子
      const pulseRadius = p.radius + Math.sin(p.pulse) * 0.5
      ctx.beginPath()
      ctx.arc(p.x, p.y, pulseRadius, 0, Math.PI * 2)
      ctx.fillStyle = `rgba(${p.color.r}, ${p.color.g}, ${p.color.b}, 0.8)`
      ctx.shadowColor = `rgba(${p.color.r}, ${p.color.g}, ${p.color.b}, 0.5)`
      ctx.shadowBlur = 10
      ctx.fill()

      // 绘制连接线
      for (let j = i + 1; j < particles.length; j++) {
        drawLine(p, particles[j])
      }
    })

    animationId = requestAnimationFrame(animate)
  }

  animate()

  // 窗口大小调整
  const handleResize = () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  }

  window.addEventListener('resize', handleResize)
}

onMounted(() => {
  initParticles()
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
})
</script>

<style scoped lang="scss">
.app-container {
  width: 100%;
  height: 100vh;
  position: relative;
  overflow: hidden;
}

.particles-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  pointer-events: none;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}
</style>
