<script setup>
import { onMounted, ref } from "vue";
import HeroBanner from "@/components/HeroBanner.vue";
import NewsBox from "@/components/NewsBox.vue";
import ShowcaseSlider from "@/components/ShowcaseSlider.vue";
import { fetchHomeNews, homeCategories } from "@/api/news.js";

const createEmptySection = ({ title }) => ({
  title,
  more: `/news/category/${encodeURIComponent(title)}`,
  items: [],
});

const initialSections = Object.fromEntries(
  homeCategories.map((section) => [section.key, createEmptySection(section)]),
);

const collegeNews = ref(initialSections.collegeNews);
const notices = ref(initialSections.notices);
const academic = ref(initialSections.academic);
const partyWork = ref(initialSections.partyWork);
const studentNews = ref(initialSections.studentNews);
const loading = ref(true);
const errorMessage = ref("");

onMounted(async () => {
  try {
    const data = await fetchHomeNews();
    collegeNews.value = data.collegeNews || initialSections.collegeNews;
    notices.value = data.notices || initialSections.notices;
    academic.value = data.academic || initialSections.academic;
    partyWork.value = data.partyWork || initialSections.partyWork;
    studentNews.value = data.studentNews || initialSections.studentNews;
    errorMessage.value = "";
  } catch (e) {
    console.error("拉取首页新闻失败：", e);
    errorMessage.value = "新闻加载失败，请稍后重试";
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <section class="home-view">
    <HeroBanner />
    <section class="section-grid">
      <NewsBox v-bind="collegeNews" :loading="loading" :error="errorMessage" />
      <ShowcaseSlider />
      <NewsBox v-bind="notices" :loading="loading" :error="errorMessage" />
      <NewsBox v-bind="academic" :loading="loading" :error="errorMessage" />
      <NewsBox v-bind="partyWork" :loading="loading" :error="errorMessage" />
      <NewsBox v-bind="studentNews" :loading="loading" :error="errorMessage" />
    </section>
  </section>
</template>
