import React from 'react';
import {Link, useNavigate} from 'react-router-dom';
import styles from './Layout.module.css';
import FrescheLogo from "../FrescheLogo/FrescheLogo.tsx";
import {UserIcon} from "@heroicons/react/24/outline";
import {Icon} from "../Icon/Icon.tsx";
import {useAuth} from "../../../hooks/useAuth.ts";
import Button from "../Button/Button.tsx";
import {config} from "../../../constants/config";

/**
 * Layout component types
 */
export interface LayoutProps {
    children: React.ReactNode;
}

/**
 * Main Layout component that provides the application shell with header, footer, and main content area
 *
 * @param children - The content to render in the main area
 */
const Layout: React.FC<LayoutProps> = ({children}) => {
    const { username, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = (): void => {
        logout();
        navigate('/login');
    };
    return (
        <div className={styles.layout_container}>
            {/* Header */}
            <header className={styles.layout_header}>
                <div className={styles.layout_header_content}>
                    <Link to="/menu" className={styles.layout_header_brand}>
                        <FrescheLogo color={"white"} height={"40px"}/>
                        <h1 className={styles.layout_header_title}>{config.APP_NAME}</h1>
                    </Link>

                    <div className={styles.layout_header_user}>
                        {username && (
                            <>
                                <span className={styles.layout_header_username} data-testid="layout-username">
                                  <Icon icon={UserIcon} size="sm" color="secondary"
                                        className={styles.layout_header_user_icon}/>
                                  Logged in as: <span className={styles.layout_header_username_text}>{username}</span>
                                </span>
                                <Button text="Logout" backgroundColor={"var(--on-brand-color)"} onClick={handleLogout} data-testid="logout-btn"/>
                            </>
                        )}
                    </div>
                </div>
            </header>

            {/* Main content */}
            <main className={styles.layout_main}>
                {children}
            </main>

            {/* Footer */}
            <footer className={styles.layout_footer}>
                <div className={styles.layout_footer_content}>
                    &copy; {new Date().getFullYear()} Fresche Solutions. All rights reserved.
                </div>
            </footer>
        </div>
    );
};

export default Layout;
export {Layout};
