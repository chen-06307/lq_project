import {createRouter, createWebHistory, type RouteRecordRaw} from 'vue-router'
import Index from '@/index/index.vue'
import Login from '@/view/Login.vue'
import Welcome from '@/view/Welcome.vue'
import RoutePlaceholder from '@/view/RoutePlaceholder.vue'
import {useUserStore} from '@/stores/user.ts'

interface MenuRoute {
    name?: string
    path?: string
    menuType?: string
    children?: MenuRoute[]
}

const dynamicComponentMap: Record<string, RouteRecordRaw['component']> = {
    '/account/user': () => import('@/view/UserManage.vue'),
    '/dashboard/account/user': () => import('@/view/UserManage.vue'),
    '/dashboard/user/userManage': () => import('@/view/UserManage.vue'),
    '/role/list': () => import('@/view/RoleInfo.vue'),
    '/dashboard/role/list': () => import('@/view/RoleInfo.vue'),
    '/dashboard/role/roleInfo': () => import('@/view/RoleInfo.vue'),
    '/permission/list': () => import('@/view/PermissionManage.vue'),
    '/dashboard/permission/list': () => import('@/view/PermissionManage.vue'),
    '/content/news': () => import('@/view/NewsManage.vue'),
    '/dashboard/content/news': () => import('@/view/NewsManage.vue'),
}

const dynamicRouteNames = new Set<string>()

const getRouteNameByPath = (path: string) => `dynamic${path.replace(/[^a-zA-Z0-9]/g, '_')}`

const isRoutableMenu = (menu: MenuRoute) => {
    return Boolean(menu.path) && (menu.menuType || '').toUpperCase() !== 'BUTTON'
}

const collectMenuRoutes = (menus: MenuRoute[] = [], routes: MenuRoute[] = []) => {
    menus.forEach((menu) => {
        if (isRoutableMenu(menu)) {
            routes.push(menu)
        }
        if (menu.children?.length) {
            collectMenuRoutes(menu.children, routes)
        }
    })

    return routes
}

const getFirstChildPath = (menu: MenuRoute): string => {
    for (const child of menu.children || []) {
        if (isRoutableMenu(child) && child.path) {
            return child.path
        }

        const descendantPath = getFirstChildPath(child)
        if (descendantPath) {
            return descendantPath
        }
    }

    return ''
}

export const registerDynamicRoutes = (menus: MenuRoute[] = []) => {
    let added = false
    const menuRoutes = collectMenuRoutes(menus)

    menuRoutes.forEach((menu) => {
        const path = menu.path!
        const component = dynamicComponentMap[path]

        const routeName = getRouteNameByPath(path)
        if (router.hasRoute(routeName)) return

        const firstChildPath = getFirstChildPath(menu)
        const route: RouteRecordRaw = component
            ? {path, name: routeName, component}
            : firstChildPath
                ? {path, name: routeName, redirect: firstChildPath}
                : {
                    path,
                    name: routeName,
                    component: RoutePlaceholder,
                    props: {title: menu.name || path},
                }

        router.addRoute('Dashboard', {
            ...route,
        })
        dynamicRouteNames.add(routeName)
        added = true
    })

    return added
}

export const resetDynamicRoutes = () => {
    dynamicRouteNames.forEach((routeName) => {
        if (router.hasRoute(routeName)) {
            router.removeRoute(routeName)
        }
    })
    dynamicRouteNames.clear()
}

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {path: '/', redirect: '/login'},
        {path: '/login', name: 'Login', component: Login},
        {
            path: '/dashboard',
            name: 'Dashboard',
            component: Index,
            redirect: '/dashboard/welcome',
            children: [
                {path: '/dashboard/welcome', name: 'Welcome', component: Welcome},
            ],
        },
    ],
})

router.beforeEach((to) => {
    const userStore = useUserStore()
    const isLoginPage = to.path === '/' || to.path === '/login'

    if (isLoginPage) {
        return true
    }

    if (!userStore.token) {
        return '/login'
    }

    const added = registerDynamicRoutes(userStore.userInfo?.menuTree || [])
    if (added) {
        return {...to, replace: true}
    }

    return true
})

export default router
