<script setup lang="ts">

import Aside from "@/index/components/aside.vue";
import Content from "@/index/components/content.vue";
</script>

<template>
  <div class="main">
    <Aside></Aside>
    <Content></Content>
  </div>
</template>

<style scoped>
  .main{
    width: 100%;
    flex: 1;
    min-height: 0;
    display: flex;
  }
</style>
