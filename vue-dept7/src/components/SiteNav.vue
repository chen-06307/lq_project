<script setup>
const navItems = [
  { label: "首页", to: { name: "home" } },
  {
    label: "学院概况",
    url: "https://www.guet.edu.cn/dept7/1109/list.htm",
    children: [
      { label: "学院简介", url: "https://www.guet.edu.cn/dept7/1118/list.htm" },
      { label: "现任领导", url: "https://www.guet.edu.cn/dept7/1119/list.htm" },
      { label: "组织机构", url: "https://www.guet.edu.cn/dept7/1120/list.htm" },
      { label: "办事指南", url: "https://www.guet.edu.cn/dept7/1121/list.htm" },
    ],
  },
  {
    label: "师资队伍",
    url: "https://www.guet.edu.cn/dept7/1110/list.htm",
    children: [
      { label: "师资队伍简介", url: "https://www.guet.edu.cn/dept7/1122/list.htm" },
      { label: "硕士博士导师", url: "https://www.guet.edu.cn/dept7/1123/list.htm" },
      { label: "按教师所在部门", url: "https://www.guet.edu.cn/dept7/1124/list.htm" },
    ],
  },
  {
    label: "本科生教育",
    url: "https://www.guet.edu.cn/dept7/1111/list.htm",
    children: [
      { label: "本科生教育", url: "https://www.guet.edu.cn/dept7/1125/list.htm" },
      { label: "创新创业", url: "https://www.guet.edu.cn/dept7/1126/list.htm" },
    ],
  },
  {
    label: "研究生教育",
    url: "https://www.guet.edu.cn/dept7/1112/list.htm",
    children: [
      { label: "学位点年度建设", url: "https://www.guet.edu.cn/dept7/xwdndjsbg/list.htm" },
      { label: "报告", url: "https://www.guet.edu.cn/dept7/xwdndjsbg/list.htm" },
    ],
  },
  {
    label: "科学研究",
    url: "https://www.guet.edu.cn/dept7/1113/list.htm",
    children: [
      { label: "科研平台", url: "https://www.guet.edu.cn/dept7/1127/list.htm" },
      { label: "研究团队", url: "https://www.guet.edu.cn/dept7/1128/list.htm" },
      { label: "科研项目", url: "https://www.guet.edu.cn/dept7/1129/list.htm" },
    ],
  },
  {
    label: "党建工作",
    url: "https://www.guet.edu.cn/dept7/1114/list.htm",
    children: [
      { label: "支部设置", url: "https://www.guet.edu.cn/dept7/1130/list.htm" },
      { label: "专题活动", url: "https://www.guet.edu.cn/dept7/1131/list.htm" },
      { label: "理论学习", url: "https://www.guet.edu.cn/dept7/1132/list.htm" },
      { label: "基层动态", url: "https://www.guet.edu.cn/dept7/1133/list.htm" },
    ],
  },
  {
    label: "学生工作",
    url: "https://www.guet.edu.cn/dept7/1115/list.htm",
    children: [
      { label: "学生活动", url: "https://www.guet.edu.cn/dept7/1134/list.htm" },
      { label: "通知公告", url: "https://www.guet.edu.cn/dept7/1135/list.htm" },
      { label: "就业指导", url: "https://www.guet.edu.cn/dept7/1136/list.htm" },
      { label: "易班动态", url: "https://www.guet.edu.cn/dept7/1137/list.htm" },
    ],
  },
  { label: "人才招聘", url: "http://www.guet.edu.cn/dept7/2022/0530/c1116a15997/page.htm" },
  { label: "理论学习", url: "https://www.guet.edu.cn/dept7/llxx/list.htm" },
];
</script>

<template>
  <nav class="site-nav">
    <ul class="first">
      <li v-for="item in navItems" :key="item.label">
        <RouterLink v-if="item.to" :to="item.to">{{ item.label }}</RouterLink>
        <a v-else :href="item.url">{{ item.label }}</a>
        <ul v-if="item.children" class="second">
          <li v-for="child in item.children" :key="child.label">
            <a :href="child.url">{{ child.label }}</a>
          </li>
        </ul>
      </li>
    </ul>
  </nav>
</template>
