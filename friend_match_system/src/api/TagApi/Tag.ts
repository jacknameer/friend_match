import { request } from "../request";

// 获取所有标签
export const getAllTags = () => {
  return request<any[]>({
    url: "/tag/all",
    method: "GET",
  });
};
