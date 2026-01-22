import { request } from "../request";

/**
 * 获取文章列表
 * @param page 当前页码
 * @param size 每页数量
 * @param filter 筛选条件 { ownerType, ownerId }
 */
export const listArticles = (
  page: number = 1,
  size: number = 10,
  filter: any = {},
) => {
  return request({
    url: `/article/list`,
    method: "GET",
    data: { page, size, ...filter },
  });
};

/**
 * 获取文章详情
 * @param id 文章ID
 */
export const getArticleById = (id: number) => {
  return request({
    url: `/article/${id}`,
    method: "GET",
  });
};

/**
 * 发布文章
 * @param data 文章数据 { title, content, tags, cover }
 */
export const createArticle = (data: any) => {
  return request({
    url: `/article/add`,
    method: "POST",
    data,
  });
};

/**
 * 删除文章
 * @param id 文章ID
 */
export const deleteArticle = (id: number) => {
  return request({
    url: `/article/delete`,
    method: "POST", // 假设后端使用POST处理删除
    data: { id },
  });
};
