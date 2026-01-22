// 后端 API 基础地址（改成你的后端地址）
const BASE_URL = "http://localhost:8080/api";

// 定义请求参数的类型
interface RequestOptions {
  url: string;
  method?: "GET" | "POST" | "PUT" | "DELETE";
  data?: Record<string, any>;
}

// 定义后端返回数据的通用类型
interface ApiResponse<T = any> {
  code: number;
  data: T;
  message: string;
}

// 封装请求函数
export const request = <T = any>(
  options: RequestOptions,
): Promise<ApiResponse<T>> => {
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || "GET",
      data: options.data || {},
      withCredentials: true, // 自动携带 Cookie
      header: {
        "Content-Type": "application/json",
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data as ApiResponse<T>);
        } else if (res.statusCode === 401) {
          uni.navigateTo({ url: "/pages/login/index" });
          reject(res);
        } else {
          uni.showToast({ title: "请求失败", icon: "none" });
          reject(res);
        }
      },
      fail: (err) => {
        uni.showToast({ title: "网络错误", icon: "none" });
        reject(err);
      },
    });
  });
};
