import { createRouter,createWebHistory } from 'vue-router'
const routes=[{path:'/login',component:()=>import('../views/Login.vue')},{path:'/',component:()=>import('../layout/AppLayout.vue'),redirect:'/dashboard',children:[
{path:'dashboard',component:()=>import('../views/Dashboard.vue'),meta:{title:'工作台'}},
{path:'students',component:()=>import('../views/Students.vue'),meta:{title:'学生管理',roles:['ADMIN']}},
{path:'teachers',component:()=>import('../views/Teachers.vue'),meta:{title:'教师管理',roles:['ADMIN']}},
{path:'courses',component:()=>import('../views/Courses.vue'),meta:{title:'课程管理',roles:['ADMIN']}},
{path:'classes',component:()=>import('../views/Classes.vue'),meta:{title:'教学班管理',roles:['ADMIN','TEACHER']}},
{path:'grade-entry',component:()=>import('../views/GradeEntry.vue'),meta:{title:'成绩录入',roles:['TEACHER']}},
{path:'audit',component:()=>import('../views/GradeAudit.vue'),meta:{title:'成绩审核',roles:['ADMIN']}},
{path:'grades',component:()=>import('../views/GradeSearch.vue'),meta:{title:'成绩查询'}},
{path:'my-grades',component:()=>import('../views/MyGrades.vue'),meta:{title:'我的成绩',roles:['STUDENT']}},
{path:'stats',component:()=>import('../views/Stats.vue'),meta:{title:'统计分析',roles:['ADMIN','TEACHER']}},
{path:'logs',component:()=>import('../views/Logs.vue'),meta:{title:'操作日志',roles:['ADMIN']}},
{path:'profile',component:()=>import('../views/Profile.vue'),meta:{title:'个人中心'}}]}]
const router=createRouter({history:createWebHistory(),routes})
router.beforeEach(to=>{const token=localStorage.getItem('grade_token');if(to.path!='/login'&&!token)return '/login';if(to.path==='/login'&&token)return '/';const user=JSON.parse(localStorage.getItem('grade_user')||'null');if(to.meta.roles&&!to.meta.roles.includes(user?.role))return '/dashboard';document.title=`${to.meta.title||'登录'} - 大学成绩管理系统`})
export default router
