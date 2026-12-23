/*
 * 所属模块：认证 F01
 * 文件职责：注册、登录、退出、CSRF及当前用户请求。
 * 对应计划：plan.md 第7步。
 * 编写说明：按职责自行编写；当前仅为占位说明。
 */
import http from '../utils/request';

//获取CSRF
export function getCsrf(){
    return http.get('/auth/csrf');
}

//登录
export function login(data){
    return http.post('/auth/login',data);
}

//注册
export function register(data){
    return http.post('/auth/register',data);
}

//退出
export function logout(){
    return http.post('/auth/logout');
}

//获取当前用户
// silent：未登录(401)时由调用方自行处理，不弹错误提示
export function getUser() {
  return http.get('/auth/me', undefined, { silent: true })
}