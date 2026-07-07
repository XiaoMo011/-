<template>
  <div id="admin-app">
    <router-view />
  </div>
</template>

<script>
export default { name: 'AdminApp' }
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: 'Microsoft YaHei', 'PingFang SC', -apple-system, sans-serif; }
#admin-app { min-height: 100vh; background: #f0f2f5; }
</style>
