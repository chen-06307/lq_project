import axios from "@/http/axios.ts";

export const getUserInfoPage = (data: any) => {
    return axios({
        url: '/api/user/page',
        method: 'POST',
        data
    })
}

export const getUserRoleIds = (id: number) => {
    return axios({
        url: `/api/user/${id}/roles`,
        method: 'GET'
    })
}

export const createUser = (data: any) => {
    return axios({
        url: '/api/user',
        method: 'POST',
        data
    })
}

export const updateUser = (id: number, data: any) => {
    return axios({
        url: `/api/user/${id}`,
        method: 'PUT',
        data
    })
}

export const deleteUser = (id: number) => {
    return axios({
        url: `/api/user/${id}`,
        method: 'DELETE'
    })
}
