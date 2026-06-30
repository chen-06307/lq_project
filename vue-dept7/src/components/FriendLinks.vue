<script setup>
const links = [
  { label: "书记信箱", email: "mathssj@guet.edu.cn", url: "https://www.guet.edu.cn/dept7/2025/0911/c1144a141651/page.htm" },
  { label: "院长信箱", email: "mathsyz@guet.edu.cn", url: "https://www.guet.edu.cn/dept7/2025/0911/c1144a141652/page.htm" },
  { label: "举报信箱", email: "mathsjb@guet.edu.cn", url: "https://www.guet.edu.cn/dept7/2025/0911/c1144a141653/page.htm" },
  { label: "桂林电子科技大学", url: "http://www.guet.edu.cn/" },
  { label: "学校本科教学服务网", url: "http://utsc.guet.edu.cn/" },
  { label: "研究生院", url: "http://gra.guet.edu.cn/" },
];
</script>

<template>
  <div class="bottom-bar">
    <div class="bottom-bar-title">友情链接</div>
    <div class="bottom-bar-links">
      <template v-for="(item, i) in links" :key="item.url">
        <a v-if="item.email" :href="'mailto:' + item.email">{{ item.label }}: {{ item.email }}</a>
        <a v-else :href="item.url">{{ item.label }}</a>
        <span v-if="i < links.length - 1" class="bl-divider">|</span>
      </template>
    </div>
  </div>
</template>
