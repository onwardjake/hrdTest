package mariadb.library;

import lombok.Data;

@Data
public class Member {
    private String memberId;
    private String name;
    private String phone;
    private String address;
}
