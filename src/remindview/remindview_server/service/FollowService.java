package remindview.remindview_server.service;

import java.util.List;

import remindview.remindview_common.domain.Follow;
import remindview.remindview_common.domain.User;
import remindview.remindview_server.repository.FollowRepository;
import remindview.remindview_server.repository.UserRepository;
import remindview.remindview_server.util.ServiceException;
import remindview.remindview_server.util.ValidateFormat;

public class FollowService {
	//사용할 레포지터리
	private final UserRepository userRepository;
	private final FollowRepository followRepository;
	//생성자
	public FollowService(UserRepository userRepository, FollowRepository followRepository){
		this.userRepository = userRepository;
		this.followRepository = followRepository;
	}
	
	//loginId 형식 검증 후 해당 아이디를 가진 User 프로필 조회
	public User searchProfile(String loginId) {
		ValidateFormat.validateFormat(loginId, "아이디");

        User targetUser = userRepository.findById(loginId);
        if (targetUser == null) {
            throw new ServiceException("존재하지 않는 사용자입니다: " + loginId);
        }
        return targetUser;
	}
	
	
	// 팔로우 (+1): 중복·자기팔로우 검증 후 저장 (알림은 FollowNService연동 지점)
    public void follow(long followerId, long followingId) {
        if (followRepository.exists(followerId, followingId)) {
            throw new ServiceException("이미 팔로우 중인 사용자입니다.");
        }

        Follow newFollow = new Follow(followerId, followingId);
        followRepository.following(newFollow);
        // 필요 시 알림 서비스 연동 (언팔로우 시에는 알림 미발송)
    }
	
 // 언팔로우 (-1): 팔로우 관계 확인 후 삭제 (알림 미발송)
    public void unfollow(long followerId, long followingId) {
        if (!followRepository.exists(followerId, followingId)) {
            throw new ServiceException("팔로우 관계가 존재하지 않습니다.");
        }

        Follow quitFollow = new Follow(followerId, followingId);
        followRepository.unfollowing(quitFollow);
    }
	
	//내가 팔로우하는 사람 목록 조회하기
	public List<Follow> searchFollowing(long followerId) {
		return followRepository.findFollowing(followerId);
	}
	
	//나를 팔로우하는 사람 목록 조회하기
	public List<Follow> searchFollower(long followingId) {
		return followRepository.findFollowers(followingId);
	}
}
