<script setup>
import { RouterLink } from "vue-router";

defineProps({
  title: { type: String, required: true },
  more: { type: String, required: true },
  items: { type: Array, required: true },
  loading: { type: Boolean, default: false },
  error: { type: String, default: "" },
  emptyText: { type: String, default: "暂无已发布新闻" },
});
</script>

<template>
  <article class="partition-box">
    <div class="box-header">
      <span class="box-title">{{ title }}</span>
      <RouterLink v-if="more.startsWith('/')" :to="more" class="box-more">more</RouterLink>
      <a v-else :href="more" class="box-more">more</a>
    </div>
    <div class="box-body">
      <p v-if="loading" class="news-state">新闻加载中...</p>
      <p v-else-if="error" class="news-state news-state-error">{{ error }}</p>
      <ul v-else-if="items.length" class="news-list">
        <li v-for="item in items" :key="item.url">
          <RouterLink
            v-if="item.id"
            :to="{ name: 'articleDetail', params: { id: item.id } }"
            target="_blank"
            rel="noopener noreferrer"
          >
            {{ item.title }}
          </RouterLink>
          <a v-else :href="item.url">{{ item.title }}</a>
          <span class="news-date">{{ item.date }}</span>
        </li>
      </ul>
      <p v-else class="news-state">{{ emptyText }}</p>
    </div>
  </article>
</template>
