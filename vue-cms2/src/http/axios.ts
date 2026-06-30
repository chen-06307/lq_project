import axios from "axios";
import {useUserStore} from "@/stores/user.ts";
import {ElMessage} from "element-plus";
import {resetDynamicRoutes} from "@/router";

const instance = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL,
    timeout: 30000,
});

const redirectToLogin = (message = '登录状态失效，请重新登录') => {
    ElMessage.error(message);
    const userStore = useUserStore();
    userStore.logout();
    resetDynamicRoutes();
    window.location.href = '/admin/login';
};

const isLoginRequest = (url?: string) => {
    return (url || '').includes('/api/auth/login');
};

instance.interceptors.request.use((config) => {
    const userStore = useUserStore();
    if (userStore.token) {
        config.headers['schoolName'] = 'guet';
        config.headers['Authorization'] = `Bearer ${userStore.token}`;
    }

    if (config.data instanceof FormData) {
        delete config.headers['Content-Type'];
        return config;
    }

    if (config.method?.toLowerCase() !== 'get') {
        config.headers['Content-Type'] = 'application/json;charset=UTF-8';
    }
    return config;
}, (error) => Promise.reject(error));

instance.interceptors.response.use(
    (response) => {
        const res = response.data;

        if (res.code === 401) {
            if (isLoginRequest(response.config?.url)) {
                return Promise.reject(new Error(res.message || '登录失败'));
            }
            redirectToLogin(res.message);
            return Promise.reject(new Error(res.message || 'Unauthorized'));
        }

        if (res.code === 403) {
            ElMessage.error(res.message || '权限不足，无法操作');
            return Promise.reject(new Error(res.message || 'Forbidden'));
        }

        if (res.code !== 200) {
            ElMessage.warning(res.message || '操作失败');
            return Promise.reject(res);
        }

        return res;
    },
    (error) => {
        if (error.response) {
            switch (error.response.status) {
                case 401:
                    if (isLoginRequest(error.config?.url)) {
                        ElMessage.error(error.response.data?.message || '登录失败');
                    } else {
                        redirectToLogin(error.response.data?.message || '登录状态失效，请重新登录');
                    }
                    break;
                case 403:
                    ElMessage.error("没有权限执行此操作");
                    break;
                case 500:
                    ElMessage.error("服务器内部错误，请稍后再试");
                    break;
                default:
                    ElMessage.error(error.response.data?.message || "网络错误");
            }
        } else {
            ElMessage.error("连接服务器失败");
        }
        return Promise.reject(error);
    }
);

export default (options: any) => instance(options);
