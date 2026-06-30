<script setup>
import { computed } from "vue";

const relatedLinks = [
  { label: "清华大学", url: "https://www.tsinghua.edu.cn/" },
  { label: "北京大学", url: "https://www.pku.edu.cn/" },
  { label: "厦门大学", url: "https://www.xmu.edu.cn/" },
  { label: "复旦大学", url: "https://www.fudan.edu.cn/" },
  { label: "上海大学", url: "https://www.shu.edu.cn/" },
];

const currentYear = computed(() => new Date().getFullYear());

const onSelect = (e) => {
  if (e.target.value) {
    window.open(e.target.value);
    e.target.value = "";
  }
};
</script>

<template>
  <div class="page-bottom">
    <div class="page-bottom-inner">
      <span class="page-bottom-copyright">
        Copyright© {{ currentYear }} All Rights Reserved. 桂林电子科技大学数学与计算科学学院
      </span>
      <div class="page-bottom-right">
        <select class="page-bottom-select" @change="onSelect">
          <option value="">== 相关链接 ==</option>
          <option v-for="item in relatedLinks" :key="item.url" :value="item.url">
            {{ item.label }}
          </option>
        </select>
        <a href="https://mwb.guet.edu.cn/login.jsp?inner=1" class="page-bottom-admin">管理入口</a>
      </div>
    </div>
  </div>
</template>
