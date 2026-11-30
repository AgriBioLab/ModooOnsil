package kr.swdl.modooonsil.common.dto;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageRequestTest {
    @Test
    void 허용된_최소_최대_페이지값을_생성한다() {
        PageRequest minimum = new PageRequest(1, 1);
        PageRequest maximum = new PageRequest(10, 100);

        assertThat(minimum.getPage()).isEqualTo(1);
        assertThat(minimum.getSize()).isEqualTo(1);
        assertThat(maximum.getPage()).isEqualTo(10);
        assertThat(maximum.getSize()).isEqualTo(100);
    }

    @Test
    void 페이지_번호가_1보다_작으면_400_오류가_발생한다() {
        assertBadRequest(() -> new PageRequest(0, 10));
    }

    @Test
    void 페이지_크기가_허용범위를_벗어나면_400_오류가_발생한다() {
        assertBadRequest(() -> new PageRequest(1, 0));
        assertBadRequest(() -> new PageRequest(1, 101));
    }

    private void assertBadRequest(Runnable action) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }
}
