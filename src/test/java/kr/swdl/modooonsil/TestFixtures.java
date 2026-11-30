package kr.swdl.modooonsil;

import kr.swdl.modooonsil.greenhouse.domain.Greenhouse;
import kr.swdl.modooonsil.greenhouse.repository.GreenhouseRepository;
import kr.swdl.modooonsil.member.domain.Member;
import kr.swdl.modooonsil.member.repository.MemberRepository;

import java.util.UUID;

/** Creates isolated database fixtures for integration tests. */
public final class TestFixtures {
    private TestFixtures() { }

    public static Long createMember(MemberRepository repository) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        Member member = Member.builder()
                .farmName("테스트 농장 " + suffix)
                .representativeName("테스트 대표자")
                .username("test_" + suffix)
                .password("test-password")
                .phoneNumber("010-0000-0000")
                .email("test_" + suffix + "@example.test")
                .farmAddress("테스트 주소")
                .farmAddressDetail("테스트 상세 주소")
                .mainCrop("장미")
                .farmDescription("통합 테스트용 농장")
                .farmBusinessNumber("TEST-" + suffix)
                .certificationStatus("미인증")
                .build();
        repository.addMember(member);
        return member.getMemberId();
    }

    public static Long createGreenhouse(GreenhouseRepository repository, Long memberId, String name) {
        Greenhouse greenhouse = Greenhouse.builder()
                .memberId(memberId)
                .greenhouseName(name + " " + UUID.randomUUID().toString().substring(0, 8))
                .greenhouseType("단동")
                .coverType("비닐")
                .buildingCount(1)
                .sideHeight(4.0)
                .width(8.0)
                .length(20.0)
                .registeredArea(160.0)
                .mediumType("수태")
                .build();
        repository.addGreenhouse(greenhouse);
        return greenhouse.getGreenhouseId();
    }
}
