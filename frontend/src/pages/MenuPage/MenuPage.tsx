import React from 'react';
import MenuEntry, {MenuEntryItemProps} from '../../components/common/MenuEntry/MenuEntry';
import styles from './MenuPage.module.css';

const MenuPage: React.FC = () => {
    const menuItems: MenuEntryItemProps[] = [
        {
            id: 'QUIZPGM',
            title: 'Quiz score',
            description: 'View and check quiz score answers',
            path: '/quiz-score/quiz-screen',
        },
    ];

    return (
        <div className={styles.menu_page} id="menu-page">
            <div className={styles.header}>
                <h1 className={styles.menu_title} id="menu-title">
                    Menu
                </h1>
            </div>

            <div className="card" id="menu-container">
                <div className={styles.menu_grid}>
                    {menuItems.map((item) => (
                        <MenuEntry
                            key={item.id}
                            id={item.id}
                            title={item.title}
                            description={item.description}
                            path={item.path}
                            disabled={item.disabled}
                            tooltip={item.tooltip}
                            entryParameters={item.entryParameters}
                            segmentParameters={item.segmentParameters}
                        />
                    ))}
                </div>
            </div>
        </div>
    );
};

export default MenuPage;
