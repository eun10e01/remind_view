package remindview.remindview_common.domain;

import java.io.Serializable;

public class Follow implements Serializable{
	private long followerId; //long으로 타입변경
	private long followingId;
	
	public Follow(long followerId, long followingId) {
		this.followerId = followerId;
		this.followingId = followingId;
	}
	
	//getter
	public long getFollowerId() {
		return followerId;
	}
	
	public long getFollowingId() {
		return followingId;
	}

}
