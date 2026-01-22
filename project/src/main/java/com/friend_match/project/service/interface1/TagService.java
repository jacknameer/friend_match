package com.friend_match.project.service.interface1;
import java.util.List;
import com.friend_match.project.entity.tag;


public interface TagService {
    //获取所有标签
    public List<tag> getAllTags();
    //获取当前用户标签
    public List<tag> getCurrentUserTags(Long userid);
    //用户标签更新
    public boolean updateUserTags(Long userid, List<Long> tagids);
    

}
