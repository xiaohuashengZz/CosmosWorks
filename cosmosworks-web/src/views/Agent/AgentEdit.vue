<template>
  <div class="placeholder-page">
    <h1>Agent 编辑</h1>
    <p>此页面正在开发中...</p>
    <button class="cyber-btn" @click="$router.push('/agents')">返回 Agent 列表</button>
  </div>
</template>

<script setup>
</script>

<style scoped lang="scss">
.placeholder-page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 60vh;
  text-align: center;

  h1 {
    font-size: 28px;
    color: var(--cyber-primary);
    margin-bottom: 12px;
  }

  p {
    color: var(--cyber-text-secondary);
    margin-bottom: 24px;
  }
}
</style>
