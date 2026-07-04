import { request } from './request'

export const adminSummary = () => request.get('/api/kitchen/admin/summary')

export const listKitchens = (params = {}) => request.get('/api/kitchen/kitchen', { params })
export const createKitchen = (data) => request.post('/api/kitchen/kitchen', data)
export const updateKitchen = (id, data) => request.put(`/api/kitchen/kitchen/${id}`, data)
export const deleteKitchen = (id) => request.delete(`/api/kitchen/kitchen/${id}`)

export const listCategories = (params = {}) => request.get('/api/kitchen/category', { params })
export const createCategory = (data) => request.post('/api/kitchen/category', data)
export const updateCategory = (id, data) => request.put(`/api/kitchen/category/${id}`, data)
export const deleteCategory = (id) => request.delete(`/api/kitchen/category/${id}`)

export const listRecipes = (params = {}) => request.get('/api/kitchen/recipe', { params })
export const getRecipe = (id) => request.get(`/api/kitchen/recipe/${id}`)
export const createRecipe = (data) => request.post('/api/kitchen/recipe', data)
export const updateRecipe = (id, data) => request.put(`/api/kitchen/recipe/${id}`, data)
export const deleteRecipe = (id) => request.delete(`/api/kitchen/recipe/${id}`)

export const listDatePlan = (params = {}) => request.get('/api/kitchen/date-plan', { params })
export const addDatePlan = (data) => request.post('/api/kitchen/date-plan', data)
export const removeDatePlan = (data) => request.delete('/api/kitchen/date-plan', { data })
export const shoppingList = (params = {}) => request.get('/api/kitchen/shopping-list', { params })

export const listFeedback = (params = {}) => request.get('/api/kitchen/feedback', { params })
export const updateFeedback = (id, data) => request.put(`/api/kitchen/feedback/${id}`, data)
