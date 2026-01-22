import { request } from "../request";

//注册接口
export const userRegister = (pararms: any) => {
  return request({
    url: "/user/register",
    method: "POST",
    data: pararms,
  });
};

//登录接口
export const userLogin = (pararms: any) => {
  return request({
    url: "/user/login",
    method: "POST",
    data: pararms,
  });
};

//获取当前的用户登录信息
export const getCurrentUser = () => {
  return request({
    url: "/user/getCurrentUser",
    method: "GET",
  });
};

//更新用户信息
export const updateUser = (data: any) => {
  return request({
    url: "/user/updateUser",
    method: "PUT",
    data,
  });
};

//根据用户id返回用户
export const getUserById = (id: number | string) => {
  return request({
    url: `/user/get/${id}`,
    method: "GET",
  });
};

// 智能匹配用户
export const matchUsers = (topN: number = 10) => {
  return request({
    url: `/user/match`,
    method: "GET",
    data: { topN },
  });
};

// 根据标签搜索用户
export const searchByTags = (tags: string[]) => {
  return request({
    url: `/user/searchByTags`,
    method: "GET",
    data: { tags },
  });
};
