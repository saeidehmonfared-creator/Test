/**
 * Generic page type matching Spring Data's Page<T> JSON serialization.
 * Backend controllers that return org.springframework.data.domain.Page
 * will serialize to this structure.
 */
export interface Page<T> {
    content: T[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number;
    numberOfElements: number;
    first: boolean;
    last: boolean;
    empty: boolean;
}
