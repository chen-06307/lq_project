import axios from "@/http/axios.ts";

export const getRoleInfoPage = (data: any) => {
    return axios({
        url: '/api/role/getRoleInfoPage',
        method: 'POST',
        data
    })
}

export const createRole = (data: any) => {
    return axios({
        url: '/api/role',
        method: 'POST',
        data
    })
}

export const updateRole = (id: number, data: any) => {
    return axios({
        url: `/api/role/${id}`,
        method: 'PUT',
        data
    })
}

export const deleteRole = (id: number) => {
    return axios({
        url: `/api/role/${id}`,
        method: 'DELETE'
    })
}

export const getPermissionTree = () => {
    return axios({
        url: '/api/role/permissionTree',
        method: 'GET'
    })
}

export const getRolePermissionIds = (roleId: number) => {
    return axios({
        url: `/api/role/${roleId}`,
        method: 'GET'
    })
}

export const authorizeRole = (data: any) => {
    return axios({
        url: '/api/role/authorize',
        method: 'POST',
        data
    })
}
