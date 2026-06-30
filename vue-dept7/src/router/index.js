import { createRouter, createWebHistory } from "vue-router";
import BaseLayout from "../layouts/BaseLayout.vue";
import HomeView from "../views/HomeView.vue";
import NewsDetail from "../views/NewsDetail.vue";
import NewsList from "../views/NewsList.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/",
      component: BaseLayout,
      children: [
        {
          path: "",
          name: "home",
          component: HomeView,
        },
        {
          path: "article/:id",
          name: "articleDetail",
          component: NewsDetail,
        },
        {
          path: "news/category/:category",
          name: "newsList",
          component: NewsList,
        },
      ],
    },
  ],
  scrollBehavior() {
    return { top: 0 };
  },
});

export default router;
