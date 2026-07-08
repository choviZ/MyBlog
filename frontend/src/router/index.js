import { createRouter, createWebHistory } from 'vue-router'
import DefaultLayout from '../layouts/DefaultLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import Home from '../views/Home.vue'
import Article from '../views/Article.vue'
import ArticleDetail from '../views/ArticleDetail.vue'
import Notes from '../views/Notes.vue'
import Login from '../views/Login.vue'
import AdminDashboard from '../views/admin/Dashboard.vue'
import AdminArticles from '../views/admin/Articles.vue'
import AdminArticleCreate from '../views/admin/ArticleCreate.vue'
import ArticleList from '../views/admin/ArticleList.vue'
import CategoryList from '../views/admin/CategoryList.vue'
import NoteList from '../views/admin/NoteList.vue'
import CommentList from '../views/admin/CommentList.vue'
import ImageList from '../views/admin/ImageList.vue'
import VisitorLog from '../views/admin/VisitorLog.vue'
import DanmakuList from '../views/admin/DanmakuList.vue'
import { recordVisit } from '../api/visitorLog'

/**
 * 获取或创建访客会话指纹，持久化在 localStorage(visitor_sid)。
 * 同一访客在同一浏览器内多次访问共享同一 sessionId，用于近似 UV 统计；
 * 用户清缓存或换浏览器则视为新会话——可接受的误差。
 */
function getOrCreateSessionId() {
  const KEY = 'visitor_sid'
  let sid = localStorage.getItem(KEY)
  if (!sid) {
    sid = (crypto?.randomUUID?.() ?? String(Date.now() + Math.random()))
    localStorage.setItem(KEY, sid)
  }
  return sid
}

const routes = [
  {
    path: '/',
    component: DefaultLayout,
    children: [
      { path: '', name: 'home', component: Home },
      { path: 'article', name: 'article', component: Article },
      { path: 'article/:id', name: 'article-detail', component: ArticleDetail },
      { path: 'notes', name: 'notes', component: Notes },
    ],
  },
  {
    path: '/admin/login',
    name: 'login',
    component: Login,
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: { name: 'admin-dashboard' },
    children: [
      { path: 'dashboard', name: 'admin-dashboard', component: AdminDashboard },
      { path: 'articles', name: 'admin-articles', component: AdminArticles },
      { path: 'articles/create', name: 'admin-article-create', component: AdminArticleCreate },
      { path: 'articles/list', name: 'admin-article-list', component: ArticleList },
      { path: 'categories', name: 'admin-categories', component: CategoryList },
      { path: 'notes', name: 'admin-notes', component: NoteList },
      { path: 'comments', name: 'admin-comments', component: CommentList },
      { path: 'images', name: 'admin-images', component: ImageList },
      { path: 'visitor-logs', name: 'admin-visitor-logs', component: VisitorLog },
      { path: 'danmaku', name: 'admin-danmaku', component: DanmakuList },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  if (to.path.startsWith('/admin') && to.name !== 'login') {
    const token = localStorage.getItem('token')
    if (!token) return { name: 'login' }
  }
  return true
})

/**
 * 路由后置钩子：每次 SPA 路由切换后异步打点。
 * 跳过 /admin/* —— 不记录博主自己的操作；
 * 文章详情页从 to.params.id 解析 articleId 一并上报。
 */
router.afterEach((to) => {
  if (to.path.startsWith('/admin')) return
  recordVisit({
    path: to.fullPath,
    routeName: to.name || undefined,
    articleId: to.params?.id != null ? Number(to.params.id) : undefined,
    referer: document.referrer || undefined,
    sessionId: getOrCreateSessionId(),
  })
})

export default router
