<template>
  <div id="user-app">
    <router-view />
  </div>
</template>

<script>
export default { name: 'UserApp' }
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: 'Microsoft YaHei', 'PingFang SC', -apple-system, sans-serif; background: #f0f2f5; }
#user-app { min-height: 100vh; }
</style>
