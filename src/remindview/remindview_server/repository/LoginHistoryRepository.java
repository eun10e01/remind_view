package remindview.remindview_server.repository;

import remindview.remindview_common.domain.LoginHistory;

public interface LoginHistoryRepository {
	void storeLoginTime(LoginHistory loginHistory);
	LoginHistory findbyId(long userId);
}
