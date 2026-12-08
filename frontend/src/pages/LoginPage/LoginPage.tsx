import React, {useState} from 'react';
import {useAuth} from '../../hooks/useAuth';
import {useNavigate} from 'react-router-dom';
import {UserIcon, LockClosedIcon, ArrowLeftOnRectangleIcon} from '@heroicons/react/24/outline';
import styles from './LoginPage.module.css';
import FrescheLogo from "../../components/common/FrescheLogo/FrescheLogo.tsx";
import Button from "../../components/common/Button/Button.tsx";
import TextInput from "../../components/common/Input/TextInput/TextInput.tsx";
import {config} from '../../constants/config';

const LoginPage: React.FC = () => {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);
    const {login} = useAuth();
    const navigate = useNavigate();

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();

        if (!username || !password) {
            setError('Username & Password are required');
            return;
        }

        setIsLoading(true);
        setError(null);

        try {
            const success = await login(username, password);

            if (!success) {
                setError('Invalid username or password');
            } else {
                // Redirect to menu page after successful login
                navigate('/menu');
            }
        } catch (err) {
            setError('An error occurred during login. Please try again.');
            console.error('Login error:', err);
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div className={styles.container}>
            <div className={styles.card}>
                <div className={styles.logo_container}>
                    <FrescheLogo color={"var(--brand-color)"} height="60px"/>
                </div>

                <h2 className={styles.title}>
                    {config.APP_NAME}
                </h2>

                {error && (
                    <div className={styles.error_message} id="login-error">
                        {error}
                    </div>
                )}

                <form onSubmit={handleSubmit}>
                    <div className={styles.form_group}>
                        <TextInput
                            label="Username"
                            icon={UserIcon}
                            id="username-input"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            disabled={isLoading}/>
                        <TextInput
                            label="Password"
                            icon={LockClosedIcon}
                            type="password"
                            id="password-input"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            className={styles.input}
                            disabled={isLoading}/>
                    </div>

                    <Button
                        icon={ArrowLeftOnRectangleIcon}
                        text={isLoading ? 'Logging in...' : 'Login'}
                        className={styles.submit_button}
                        type="submit"
                        id="login-button"
                        disabled={isLoading}
                    />
                </form>

                <div className={styles.footer}>
                    Enter your IBM i credentials to access the system
                </div>
            </div>
        </div>
    );
};

export default LoginPage;
