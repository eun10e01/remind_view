package remindview.remindview_server.service;

import java.time.LocalDateTime;

import remindview.remindview_common.domain.LoginHistory;
import remindview.remindview_common.domain.User;
import remindview.remindview_server.repository.LoginHistoryRepository;
import remindview.remindview_server.repository.UserRepository;
import remindview.remindview_server.util.ServiceException;
import remindview.remindview_server.util.Sha256ToHex;
import remindview.remindview_server.util.ValidateFormat;

public class UserService {
    // 사용할 레포지터리
    private final UserRepository userRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final Sha256ToHex sha256ToHex;

    public UserService(UserRepository userRepository, LoginHistoryRepository loginHistoryRepository, Sha256ToHex sha256ToHex) {
        this.userRepository = userRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.sha256ToHex = sha256ToHex;
    }
    
    //기존 UserService 생성자만 쓰는 곳에 오류 나지 않도록
    public UserService(UserRepository userRepository, LoginHistoryRepository loginHistoryRepository) {
        this.userRepository = userRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.sha256ToHex = new Sha256ToHex();
    }

    // 회원가입-입력 형식 검증 + 아이디 중복 확인 후 저장
    public void signup(User user) {
        if (user == null) {
            throw new ServiceException("해당 회원 정보가 존재하지 않습니다.");
        }
        
        ValidateFormat.validateFormat(user.getLoginId(), "아이디");
        ValidateFormat.validateFormat(user.getPassword(), "비밀번호");
        ValidateFormat.validateFormat(user.getNickname(), "닉네임");

        if (Boolean.TRUE.equals(userRepository.existsByLoginId(user.getLoginId()))) {
            throw new ServiceException("중복된 아이디입니다.");
        }
        
        String hashedPassword = sha256ToHex.encrypt(user.getPassword());
        User newUser = new User(user.getUserId(), user.getLoginId(), hashedPassword, user.getNickname());
        userRepository.storeUser(newUser);
    }

    // 로그인-아이디 존재 여부 및 비밀번호 일치 확인 후 User 반환
    public User login(String loginId, String password) { 
    	//여기서 패스워드는 사용자가 입력한, 해싱되지 않은 패스워드
        if (loginId == null || password == null) {
            throw new ServiceException("아이디 또는 비밀번호가 비어 있습니다.");
        }

        User loginUser = userRepository.findById(loginId);
        
        if (loginUser == null) {
            throw new ServiceException("존재하지 않는 아이디입니다.");
        }
        //입력받은 패스워드를 해싱한 값과 해당 아이디의 실제 해싱한 패스워드 비교
        String hashedInput = sha256ToHex.encrypt(password);
        
        if (!hashedInput.equals(loginUser.getPassword())) {
            throw new ServiceException("비밀번호가 일치하지 않습니다.");
        } 
        
        LoginHistory loginHistory = new LoginHistory(loginUser.getUserId(), LocalDateTime.now(), null);
        loginHistoryRepository.storeLoginTime(loginHistory);
        
        System.out.println(loginUser.getNickname() + "님, 환영합니다!");
        
        return loginUser;
    }

    // 로그아웃 - 현재 로그인 상태 해제
    public void logout(long userId) {
        if (userId <= 0) {
            throw new ServiceException("유효하지 않은 userId입니다: " + userId);
        }
        
        LoginHistory loginHistory = new LoginHistory(userId, null, LocalDateTime.now());
        loginHistoryRepository.storeLoginTime(loginHistory);
        System.out.println("로그아웃되었습니다.");
    }
    
    //userId로 사용자 정보 조회
    public User getUser(long userId) {
        User user = userRepository.findByUserId(userId);

        if (user == null) {
            throw new ServiceException("존재하지 않는 사용자입니다.");
        }

        return user;
    }
}