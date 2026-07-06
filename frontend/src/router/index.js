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

export default router
