import { request } from "../request";

/**
 * 上传文件
 * @param filePath 文件临时路径
 */
export const uploadFile = (filePath: string) => {
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: "http://localhost:8080/api/file/upload", // 也可以提取到 request.ts 的 BASE_URL
      filePath: filePath,
      name: "file",
      header: {
        // 如果需要 token，这里也要加上
        // "Authorization": uni.getStorageSync("token")
      },
      success: (uploadFileRes) => {
        if (uploadFileRes.statusCode === 200) {
          try {
            const data = JSON.parse(uploadFileRes.data);
            resolve(data);
          } catch (e) {
            reject(e);
          }
        } else {
          reject(uploadFileRes);
        }
      },
      fail: (err) => {
        reject(err);
      },
    });
  });
};
