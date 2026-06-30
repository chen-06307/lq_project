const BASE_URL = import.meta.env.VITE_API_BASE_URL || "/api";

export const homeCategories = [
  { key: "collegeNews", title: "学院新闻" },
  { key: "notices", title: "通知公告" },
  { key: "academic", title: "学术活动" },
  { key: "partyWork", title: "党建工作" },
  { key: "studentNews", title: "学工新闻" },
];

async function request(path, options = {}) {
  const { signal, ...restOptions } = options;
  const res = await fetch(BASE_URL + path, {
    headers: {
      "Content-Type": "application/json;charset=UTF-8",
      ...(restOptions.headers || {}),
    },
    ...restOptions,
    signal,
  });

  if (!res.ok) throw new Error(`请求失败 ${res.status} ${path}`);

  const result = await res.json();
  if (result.code && result.code !== 200) {
    throw new Error(result.message || "请求失败");
  }
  return result.data ?? result;
}

function formatNewsDate(value) {
  if (!value) return "";
  const normalized = value.replace("T", " ");
  const [, month, day] = normalized.match(/^\d{4}-(\d{2})-(\d{2})/) || [];
  return month && day ? `${month}/${day}` : normalized.slice(0, 10);
}

function normalizeNewsItem(item) {
  return {
    ...item,
    id: String(item.id),
    url: `/article/${item.id}`,
    date: formatNewsDate(item.publishTime || item.updateTime || item.createTime),
  };
}

function createPageRequest({ category, keyword = "", currentPage = 1, pageSize = 8 } = {}) {
  return {
    currentPage,
    pageSize,
    params: [
      { name: "category", value: category || "" },
      { name: "keyword", value: keyword },
    ],
  };
}

export function fetchPublicNewsPage(options = {}) {
  const { signal, ...pageOptions } = options;
  return request("/news/public/page", {
    method: "POST",
    body: JSON.stringify(createPageRequest(pageOptions)),
    signal,
  });
}

export async function fetchNewsList(options = {}) {
  const page = await fetchPublicNewsPage(options);
  return {
    ...page,
    records: (page.records || []).map(normalizeNewsItem),
  };
}

export async function fetchNewsByCategory(category, pageSize = 8) {
  const page = await fetchNewsList({ category, pageSize });
  return page.records;
}

export async function fetchHomeNews() {
  const results = await Promise.allSettled(
    homeCategories.map(async (section) => {
      const items = await fetchNewsByCategory(section.title);
      const more = `/news/category/${encodeURIComponent(section.title)}`;
      return { key: section.key, title: section.title, more, items };
    }),
  );

  const sections = {};
  results.forEach((result, index) => {
    const section = homeCategories[index];
    if (result.status === "fulfilled") {
      sections[result.value.key] = {
        title: result.value.title,
        more: result.value.more,
        items: result.value.items,
      };
    } else {
      sections[section.key] = {
        title: section.title,
        more: `/news/category/${encodeURIComponent(section.title)}`,
        items: [],
      };
    }
  });

  return sections;
}

export async function fetchNewsDetail(id, signal) {
  const news = await request(`/news/public/${id}`, { signal });
  return normalizeNewsItem(news);
}
