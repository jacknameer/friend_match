import { request } from "@/api/request";

// ============ 类型定义 ============

// 队伍实体类型（对应后端 Team entity）
export interface Team {
  id: number;
  name: string;
  description: string;
  avatarUrl?: string;
  maxNum: number;
  password?: string;
  status: number; // 0-公开, 1-私有, 2-加密
  expireTime?: string;
  userId: number; // 队长ID
  createTime: string;
  updateTime: string;
}

// 创建队伍请求参数
export interface CreateTeamParams {
  name: string;
  description: string;
  maxNum: number;
  status: number;
  password?: string;
  expireTime?: string;
}

// 加入队伍请求参数
export interface JoinTeamParams {
  teamId: number;
  password?: string;
}

// ============ API 方法 ============

/**
 * 获取公开队伍列表
 */
export const getOpenTeamList = () => {
  return request<Team[]>({
    url: "/team/get_open_team_list",
    method: "GET",
  });
};

/**
 * 创建队伍
 */
export const createTeam = (data: CreateTeamParams) => {
  return request<Team>({
    url: "/team/creat_team",
    method: "POST",
    data,
  });
};

/**
 * 加入队伍
 */
export const joinTeam = (data: JoinTeamParams) => {
  return request<boolean>({
    url: "/team/join_team",
    method: "POST",
    data,
  });
};

/**
 * 退出队伍
 * @param teamId 队伍ID
 */
export const quitTeam = (teamId: number) => {
  return request<boolean>({
    url: "/team/quit_team",
    method: "POST",
    data: { teamId },
  });
};

/**
 * 解散队伍（队长操作）
 * @param teamId 队伍ID
 */
export const deleteTeam = (teamId: number) => {
  return request<boolean>({
    url: "/team/delete_team",
    method: "POST",
    data: { teamId },
  });
};

/**
 * 获取我创建的队伍
 */
export const getMyCreateTeams = () => {
  return request<Team[]>({
    url: "/team/get_my_create_teams",
    method: "GET",
  });
};

/**
 * 获取我加入的队伍
 */
export const getMyJoinTeams = () => {
  return request<Team[]>({
    url: "/team/get_my_join_teams",
    method: "GET",
  });
};
