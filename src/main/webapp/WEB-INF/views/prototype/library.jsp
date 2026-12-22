<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<c:url var="lessonUrl" value="/ui-preview">
    <c:param name="screen" value="lesson" />
</c:url>
<c:url var="uploadUrl" value="/ui-preview">
    <c:param name="screen" value="upload" />
</c:url>

<t:layout pageTitle="${pageTitle}" activePage="library" previewMode="${previewMode}">
    <section class="page-hero page-hero--small">
        <div class="container">
            <span class="eyebrow">THƯ VIỆN CỘNG ĐỒNG</span>
            <h1>Tìm bài nghe phù hợp với bạn</h1>
            <p>Chọn chủ đề và trình độ để tìm bài nghe, sau đó luyện tập theo từng đoạn phụ đề.</p>
        </div>
    </section>

    <section class="section">
        <div class="container">
            <div class="library-toolbar">
                <div class="library-toolbar__top">
                    <label class="search-field" for="lesson-search">
                        <span class="search-field__icon" aria-hidden="true">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                 stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="10.8" cy="10.8" r="6.8"></circle>
                                <path d="m16 16 4.2 4.2"></path>
                            </svg>
                        </span>
                        <span class="sr-only">Tìm bài nghe</span>
                        <input id="lesson-search" type="search"
                               placeholder="Tìm theo tên bài nghe hoặc chủ đề"
                               disabled aria-disabled="true">
                    </label>
                    <span class="toolbar-note">Tìm kiếm sẽ được kết nối khi triển khai LESS.</span>
                </div>

                <div class="filter-panel">
                    <div class="filter-group">
                        <strong>Chủ đề</strong>
                        <div class="filter-chips">
                            <button class="filter-chip is-selected" type="button" disabled>Tất cả</button>
                            <button class="filter-chip" type="button" disabled>Đời sống</button>
                            <button class="filter-chip" type="button" disabled>Du lịch</button>
                            <button class="filter-chip" type="button" disabled>Công việc</button>
                            <button class="filter-chip" type="button" disabled>Giáo dục</button>
                        </div>
                    </div>
                    <div class="filter-group">
                        <strong>Trình độ</strong>
                        <div class="filter-chips">
                            <button class="filter-chip is-selected" type="button" disabled>Tất cả</button>
                            <button class="filter-chip" type="button" disabled>A1–A2</button>
                            <button class="filter-chip" type="button" disabled>B1–B2</button>
                            <button class="filter-chip" type="button" disabled>C1–C2</button>
                        </div>
                    </div>
                </div>
            </div>

            <div class="section-heading section-heading--row library-results-heading">
                <div>
                    <h2>Bài nghe được chia sẻ</h2>
                    <p>3 bài dữ liệu mẫu để xem trước cách hiển thị thư viện.</p>
                </div>
                <a class="button button--outline button--small" href="${uploadUrl}">＋ Đăng bài nghe</a>
            </div>

            <div class="lesson-grid">
                <t:lesson-card title="A Morning at the Coffee Shop" level="A2"
                               topic="ĐỜI SỐNG" duration="03:42"
                               description="Luyện nghe một cuộc hội thoại quen thuộc tại quán cà phê."
                               author="Alex Morgan" href="${lessonUrl}" />
                <t:lesson-card title="Planning a Weekend Trip" level="B1"
                               topic="DU LỊCH" duration="05:16"
                               description="Nghe cách trao đổi lịch trình và lựa chọn điểm đến."
                               author="Mia Nguyen" href="${lessonUrl}" />
                <t:lesson-card title="A Small Change, A Big Impact" level="B2"
                               topic="LỐI SỐNG" duration="06:08"
                               description="Một đoạn nói về thay đổi nhỏ trong thói quen hằng ngày."
                               author="ListenLab sample" href="${lessonUrl}" />
            </div>

            <div class="empty-state">
                <span class="empty-state__icon" aria-hidden="true">⌕</span>
                <h3>Trạng thái danh sách trống</h3>
                <p>Khi chưa có bài nào phù hợp bộ lọc, trang sẽ hiển thị hướng dẫn thay vì để một vùng nội dung trống.</p>
                <a class="text-link" href="${uploadUrl}">Tìm hiểu cách chia sẻ bài nghe →</a>
            </div>
        </div>
    </section>
</t:layout>
