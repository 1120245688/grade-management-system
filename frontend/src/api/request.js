import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
const request = axios.create({ baseURL: '/api', timeout: 20000 })
request.interceptors.request.use(config => { const token=localStorage.getItem('grade_token'); if(token) config.headers.Authorization=`Bearer ${token}`; return config })
request.interceptors.response.use(response => { const body=response.data; if(body.code===200)return body.data; ElMessage.error(body.message||'操作失败'); return Promise.reject(new Error(body.message)) }, error => { const message=error.response?.data?.message||'网络连接失败，请确认后端已启动'; ElMessage.error(message); if(error.response?.status===401){localStorage.removeItem('grade_token');localStorage.removeItem('grade_user');router.push('/login')} return Promise.reject(error) })
export default request
