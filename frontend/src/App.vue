<template>
  <router-view />
</template>

<script setup>
</script>

<style>
/* 全局样式 - 专业蓝色主题 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  background-color: #f0f2f5;
  color: #333;
}
/* 全局滚动条样式 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 3px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
/* Element Plus 主题色覆盖 */
:root {
  --el-color-primary: #2D8CF0;
  --el-color-primary-light-3: #5AABF5;
  --el-color-primary-light-5: #7EC0F8;
  --el-color-primary-light-7: #A5D5FA;
  --el-color-primary-light-8: #BDE1FC;
  --el-color-primary-light-9: #D6EDFD;
  --el-color-primary-dark-2: #2478D0;
}
</style>
