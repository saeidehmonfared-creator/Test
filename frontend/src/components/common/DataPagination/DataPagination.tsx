import React, {useMemo} from 'react';
import {
    ChevronDoubleLeftIcon,
    ChevronDoubleRightIcon,
    ChevronLeftIcon,
    ChevronRightIcon
} from '@heroicons/react/24/outline';
import styles from './DataPagination.module.css';

/**
 * Data Pagination component types
 */
export interface DataPaginationProps {
    currentPage: number;
    totalPages: number;
    totalElements: number;
    pageSize: number;
    onPageChange: (page: number) => void;
    onPageSizeChange: (size: number) => void;
    pageSizeOptions?: number[];
    disabled?: boolean;
    recordLabel?: string;
}

const DataPagination: React.FC<DataPaginationProps> = ({
                                                           currentPage,
                                                           totalPages,
                                                           totalElements,
                                                           pageSize,
                                                           onPageChange,
                                                           onPageSizeChange,
                                                           pageSizeOptions = [10, 20, 50, 100],
                                                           disabled = false,
                                                           recordLabel = 'records'
                                                       }) => {
    const currentPageDisplay = currentPage + 1; // Convert from 0-based to 1-based for display

    const pageNumbers = useMemo(() => {
        const pages: number[] = [];
        const maxVisiblePages = 7;

        if (totalPages <= maxVisiblePages) {
            for (let i = 1; i <= totalPages; i++) {
                pages.push(i);
            }
        } else {
            const halfVisible = Math.floor(maxVisiblePages / 2);
            let start = Math.max(1, currentPageDisplay - halfVisible);
            const end = Math.min(totalPages, start + maxVisiblePages - 1);

            if (end - start + 1 < maxVisiblePages) {
                start = Math.max(1, end - maxVisiblePages + 1);
            }

            for (let i = start; i <= end; i++) {
                pages.push(i);
            }
        }

        return pages;
    }, [currentPageDisplay, totalPages]);

    const handlePageClick = (page: number): void => {
        if (!disabled && page !== currentPageDisplay && page >= 1 && page <= totalPages) {
            onPageChange(page - 1); // Convert back to 0-based
        }
    };

    const handlePageSizeChange = (newSize: number): void => {
        if (!disabled && newSize !== pageSize) {
            onPageSizeChange(newSize);
        }
    };

    const getStartRecord = (): number => {
        return totalElements === 0 ? 0 : currentPage * pageSize + 1;
    };

    const getEndRecord = (): number => {
        return Math.min((currentPage + 1) * pageSize, totalElements);
    };

    if (totalElements === 0) {
        return (
            <div className={styles.global_actions_toolbar} data-testid="pagination-container">
                <div className={styles.pagination_no_records} data-testid="pagination-no-records">
                    No {recordLabel} found
                </div>
            </div>
        );
    }

    return (
        <div className={styles.container} data-testid="pagination-container">
            <div className={styles.pagination_info} data-testid="pagination-info">
                <span>
                  Showing {getStartRecord()} to {getEndRecord()} of {totalElements} {recordLabel}
                </span>
                <span>
                  Page {currentPageDisplay} of {totalPages}
                </span>
            </div>

            <div className={styles.pagination_buttons} data-testid="pagination-buttons">
                <button
                    type="button"
                    className={`${styles.pagination_btn} ${styles.rounded_l}`}
                    onClick={() => handlePageClick(1)}
                    disabled={disabled || currentPageDisplay === 1}
                    title="First Page"
                    data-testid="pagination-first"
                >
                    <ChevronDoubleLeftIcon className={styles.pagination_icon}/>
                </button>

                <button
                    type="button"
                    className={styles.pagination_btn}
                    onClick={() => handlePageClick(currentPageDisplay - 1)}
                    disabled={disabled || currentPageDisplay === 1}
                    title="Previous Page"
                    data-testid="pagination-prev"
                >
                    <ChevronLeftIcon className={styles.pagination_icon}/>
                </button>

                <div className={styles.pagination_page_numbers}>
                    {pageNumbers.map((pageNum: number) => (
                        <button
                            key={pageNum}
                            type="button"
                            className={`${styles.pagination_btn} ${styles.min_width} ${
                                pageNum === currentPageDisplay ? styles.pagination_btn_active : ''
                            }`}
                            onClick={() => handlePageClick(pageNum)}
                            disabled={disabled}
                            data-testid={`pagination-page-${pageNum}`}
                        >
                            {pageNum}
                        </button>
                    ))}
                </div>

                <button
                    type="button"
                    className={styles.pagination_btn}
                    onClick={() => handlePageClick(currentPageDisplay + 1)}
                    disabled={disabled || currentPageDisplay === totalPages}
                    title="Next Page"
                    data-testid="pagination-next"
                >
                    <ChevronRightIcon className={styles.pagination_icon}/>
                </button>

                <button
                    type="button"
                    className={`${styles.pagination_btn} ${styles.rounded_r}`}
                    onClick={() => handlePageClick(totalPages)}
                    disabled={disabled || currentPageDisplay === totalPages}
                    title="Last Page"
                    data-testid="pagination-last"
                >
                    <ChevronDoubleRightIcon className={styles.pagination_icon}/>
                </button>
            </div>

            <div className={styles.pagination_page_size} data-testid="pagination-page-size">
                <label htmlFor="pageSize">Items per page:</label>
                <select
                    id="pageSize"
                    value={pageSize}
                    onChange={(e) => handlePageSizeChange(parseInt(e.target.value))}
                    disabled={disabled}
                >
                    {pageSizeOptions.map((size: number) => (
                        <option key={size} value={size}>
                            {size}
                        </option>
                    ))}
                </select>
            </div>
        </div>
    );
};

export default DataPagination;
export {DataPagination};
