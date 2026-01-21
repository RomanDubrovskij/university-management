package com.foxminded.foxstudent108237.university_cms.domain.models.dto.view;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

public class PaginationContainer {

    private final Page<?> page;
    private final Set<Integer> pageNumbers;

    private static final List<Integer> PAGE_SIZES = List.of(5, 10, 20, 50, 100);
    private static final int MAX_PAGES_TO_SHOW = 3;

    public PaginationContainer(Page<?> page) {
        this.page = page;
        this.pageNumbers = generatePageNumbers();
    }

    public String getResetUrl() {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(ServletUriComponentsBuilder.fromCurrentRequest().build().getPath())
                .build()
                .toUriString();
    }

    public String getSortHeaderUrl(String field) {
        return getCurrentRequest()
                .replaceQueryParam("page", 0)
                .replaceQueryParam("sort", getNextSortParam(field))
                .build()
                .toUriString();
    }

    public String getSortDirection(String field) {
        return page.getSort().getOrderFor(field).getDirection().name();
    }

    public String getPageUrl(int targetPage) {
        return getCurrentRequest()
                .replaceQueryParam("page", targetPage)
                .build()
                .toUriString();
    }

    private ServletUriComponentsBuilder getCurrentRequest() {
        return ServletUriComponentsBuilder.fromCurrentRequest();
    }

    private String getNextSortParam(String field) {
        Sort.Order order = page.getSort().getOrderFor(field);
        String direction;
        if (order.isAscending()) {
            direction = "desc";
        } else {
            direction = "asc";
        }
        return field + "," + direction;
    }

    public boolean isCurrentPage(int targetPage) {
        return page.getNumber() + 1 == targetPage;
    }

    public boolean isFirstPage() {
        return page.getTotalPages() <= 1 || page.getNumber() == 0;
    }

    public boolean isLastPage() {
        int totalPages = page.getTotalPages();
        return totalPages <= 1 || (page.getNumber() + 1 == totalPages);
    }

    public String getCurrentPageUrl(int targetPage) {
        return getPageUrl(targetPage - 1);
    }

    public String getFirstPageUrl() {
        return getPageUrl(0);
    }

    public String getLastPageUrl() {
        return getPageUrl(page.getTotalPages() - 1);
    }

    public String getNextPageUrl() {
        return getPageUrl(page.getNumber() + 1);
    }

    public String getPreviousPageUrl() {
        return getPageUrl(page.getNumber() - 1);
    }

    public Page<?> getPage() {
        return page;
    }

    public Set<Integer> getPageNumbers() {
        return pageNumbers;
    }

    public List<Integer> getPageSizes() {
        return PAGE_SIZES;
    }

    private Set<Integer> generatePageNumbers() {
        Set<Integer> pageNumbers = new HashSet<>();
        int totalPages = page.getTotalPages();
        if (totalPages == 0) {
            pageNumbers.add(1);
        } else {
            int currentPage = page.getNumber() + 1;
            int startPage = Math.max(1, currentPage - (MAX_PAGES_TO_SHOW / 2));
            int endPage = Math.min(totalPages, startPage + MAX_PAGES_TO_SHOW - 1);
            if (endPage - startPage + 1 < MAX_PAGES_TO_SHOW) {
                startPage = Math.max(1, endPage - MAX_PAGES_TO_SHOW + 1);
            }
            IntStream.rangeClosed(startPage, endPage).boxed().forEach(pageNumbers::add);
        }
        return pageNumbers;
    }
}