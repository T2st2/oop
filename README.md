# oop

# Main
프로그램의 시작
로그인 회원가입 종료를 보여줌
로그인에 성공하면 BookMenu.run 을 호출하고 로그아웃하면 첫 화면으로 돌아옴

# Login
로그인과 회원 가입
입력을 받은 결과를 UserRepository 에 요청한 뒤 결과를 보여줌

# User
사용자 공통 정보를 정의하는 추상클래스, 아이디 비번 이름을 private 필드로 갖고 하위 클래스가 showUserType()을 구현

# Member
User를 상속하는 일반회원 클래스.
공통 정보는 부모클래스에서 관리하고, showUserType()을 호출하면 일반회원입니다를 출력.

# UserRepository
회원 정보를 저장하고 인증
가입 시 중복 아이디 검사
아이디 이름 비번을 members.properties에 저장
로그인할 땐 입력한 비번의 해시를 계산해 저장된 값과 비교


# <은닉성>
User - private String id, pssword, name
외부 클래스는 필드에 직접 접근하지 못함
getId, getPassword, getName 을 통해 값을 읽는다.

# <상속성>
Member - public class Member extends User 와 super(id, password, name)
Member는 User가 정의한 공통 정보와 getter를 재사용함.
생성할 땐 super로 부모 생성자를 호출하여 아이디와 비번 이름을 초기화함.

# <다형성>
Login - User member = new Member(id,password,name); 
UserRepository - ArrayList<User>
실제 객체는 Member지만 로그인과 저장소 코드는 부모 타입인 User로 다룸.
Main에서도 로그인 결과를 User loginUser로 받아 아이디와 이름을 사용.


# <추상성>
User - ublic abstract class User 와 public abstract void showUserType
User는 모든 사용자 유형이 showUserType()을 제공해야 한다는 규약을 정의.
구체적인 동장은Member가 @override로 구현, 호출되면 일반 회원입니다를 출력.

