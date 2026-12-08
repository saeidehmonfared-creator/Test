import React from 'react';
import GlobalActionsToolbar, { ActionButton } from '../GlobalActionsToolbar/GlobalActionsToolbar';
import styles from './PageLayout.module.css';

/**
 * Message type for displaying notifications
 */
export type MessageType = 'success' | 'error' | 'warning' | 'info';

/**
 * Message object structure
 */
export interface PageMessage {
	/** The message text to display */
	text: string;
	/** The type of message (determines styling) */
	type: MessageType;
}

/**
 * PageLayout component props
 */
export interface PageLayoutProps {
	/** The main title displayed at the top of the page */
	pageTitle: string;
	/** Additional details or description about the page */
	pageDetails?: string;
	/** Array of action buttons to display in the header toolbar */
	headerButtons?: ActionButton[];
	/** The main content to render in the page body */
	children: React.ReactNode;
	/** Optional CSS class name for custom styling */
	className?: string;
	/** Whether the page is in a loading state */
	isLoading?: boolean;
	/** Optional Message object with type and text */
	message?: PageMessage;
}

/**
 * PageLayout - A reusable page layout skeleton component
 *
 * Provides a consistent structure for pages with:
 * - Page header with title, type, and details
 * - Optional action buttons toolbar
 * - Main content area
 *
 * @example
 * ```tsx
 * <PageLayout
 *   pageTitle="User Management"
 *   pageDetails="Manage system users and permissions"
 *   headerButtons={[
 *     { key: 'add', label: 'Add User', icon: PlusIcon, onClick: handleAdd },
 *     { key: 'refresh', label: 'Refresh', icon: ArrowPathIcon, onClick: handleRefresh }
 *   ]}
 * >
 *   <DataGrid data={users} columns={columns} />
 * </PageLayout>
 * ```
 */
const PageLayout: React.FC<PageLayoutProps> = ({
	pageTitle,
	pageDetails,
	headerButtons = [],
	children,
	className = '',
	isLoading = false,
	message,
}) => {
	return (
		<>
			<div className={`card ${className} ${styles.page_content_container} ${styles.page_card}`} data-testid="page-layout">
				{/* Page Header */}
				<div className={`card-header ${styles.page_layout_card_header}`} data-testid="page-header">
					{/* Title and Buttons Row - Vertically Centered */}
					<div className={styles.page_layout_header}>
						<h1 className={`card-title ${styles.page_layout_title}`} data-testid="page-title">{pageTitle}</h1>

						{/* Action Buttons Toolbar - Inline with Title */}
						{headerButtons.length > 0 && (
							<div className={styles.page_layout_actions}>
								<GlobalActionsToolbar primaryActions={headerButtons} disabled={isLoading} />
							</div>
						)}
					</div>

					{/* Page Details - Below Title/Buttons Row */}
					{pageDetails && <p className={styles.page_layout_details}>{pageDetails}</p>}
				</div>
			</div>

			{/* Message Display Card */}
			{message && (
				<div className={message ? styles[`message_${message.type}`] : styles.message_info} data-testid={`page-message-${message.type}`}>
					<div className={message ? styles[`message_${message.type}_text`] : styles.message_info_text}>
						{message.text}
					</div>
				</div>
			)}

			<div className={`card ${className} ${styles.page_content_container} ${styles.page_body_card}`}>
				{/* Page Body */}
				<div className="card-body">
					{/* Main Content */}
					<div className={styles.page_layout_content} data-testid="page-content">{children}</div>
				</div>
			</div>
		</>
	);
};

export default PageLayout;
export { PageLayout };
