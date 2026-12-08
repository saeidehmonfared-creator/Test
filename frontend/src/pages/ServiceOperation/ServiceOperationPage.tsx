import React, { useState } from 'react';
import { Tab } from '@headlessui/react';
import { CheckCircleIcon, XCircleIcon, ArrowPathIcon } from '@heroicons/react/24/outline';
import { serviceOperations } from './serviceOperationConfig';
import { ServiceMethod } from '../../types/service';
import styles from './ServiceOperationPanel.module.css';
import Button from '../../components/common/Button/Button';

/**
 * Execution result with metadata
 */
interface ExecutionResult {
  data: any;
  timestamp: Date;
  duration: number;
  success: boolean;
  error?: string;
}

/**
 * Unified Service Operation Page
 * 
 * A data-driven page that consolidates multiple service interfaces.
 * All service configurations are centralized in serviceOperationConfig.ts.
 * 
 * To add a new service:
 * 1. Update serviceOperationConfig.ts
 * 2. Add a new ServiceOperation entry to the serviceOperations array
 * 3. The UI will automatically render the new service tab and methods
 */
const ServiceOperationPage: React.FC = () => {
  // Service selection state
  const [activeServiceIndex, setActiveServiceIndex] = useState<number>(0);
  
  // Execution state
  const [result, setResult] = useState<ExecutionResult | null>(null);
  const [loading, setLoading] = useState(false);
  const [lastMethod, setLastMethod] = useState<ServiceMethod | null>(null);

  /**
   * Execute a service method and track metadata
   */
  const executeMethod = async (method: ServiceMethod) => {
    setLoading(true);
    setLastMethod(method);
    const startTime = performance.now();

    try {
      const data = await method.handler();
      const duration = performance.now() - startTime;
      
      setResult({
        data,
        timestamp: new Date(),
        duration,
        success: true
      });
    } catch (err: any) {
      const duration = performance.now() - startTime;
      
      setResult({
        data: null,
        timestamp: new Date(),
        duration,
        success: false,
        error: err.message || 'An error occurred'
      });
    } finally {
      setLoading(false);
    }
  };

  /**
   * Clear current results
   */
  const handleClear = () => {
    setResult(null);
    setLastMethod(null);
  };

  /**
   * Retry last executed method
   */
  const handleRetry = () => {
    if (lastMethod) {
      executeMethod(lastMethod);
    }
  };

  /**
   * Copy result to clipboard
   */
  const handleCopy = () => {
    if (result?.data) {
      navigator.clipboard.writeText(JSON.stringify(result.data, null, 2));
    }
  };

  /**
   * Parse and extract key information from result
   */
  const getSummaryInfo = (): Record<string, any> | null => {
    if (!result?.data) return null;

    const summary: Record<string, any> = {};

    // Extract common fields
    if (typeof result.data === 'object') {
      // Look for common patterns
      Object.keys(result.data).forEach(key => {
        const value = result.data[key];
        const lowerKey = key.toLowerCase();

        // Highlight important fields
        if (
          lowerKey.includes('id') ||
          lowerKey.includes('count') ||
          lowerKey.includes('status') ||
          lowerKey.includes('total') ||
          lowerKey.includes('message') ||
          lowerKey === 'success'
        ) {
          summary[key] = value;
        }
      });

      // If no important fields found, show first few fields
      if (Object.keys(summary).length === 0) {
        const keys = Object.keys(result.data).slice(0, 5);
        keys.forEach(key => {
          summary[key] = result.data[key];
        });
      }
    }

    return Object.keys(summary).length > 0 ? summary : null;
  };

  return (
    <div className="section-spacing">
      {/* Page Header */}
      <div className="page-header">
        <h1 className="page-title">Services</h1>
        <p className="page-subtitle">Backend services without screens</p>
      </div>

      {/* Service Tabs */}
      <div className="card">
        <Tab.Group selectedIndex={activeServiceIndex} onChange={setActiveServiceIndex}>
          <Tab.List className={styles.tabs_nav}>
            {serviceOperations.map((operation) => (
              <Tab
                key={operation.id}
                className={({ selected }) =>
                  `${styles.tab_button} ${selected ? styles.tab_button_active : ''}`
                }
              >
                {operation.label}
              </Tab>
            ))}
          </Tab.List>

          <Tab.Panels>
            {serviceOperations.map((operation) => (
              <Tab.Panel key={operation.id} className={styles.tabs_content}>
                <div className={styles.panel_container}>
                  {/* Header */}
                  <div className={styles.panel_header}>
                    <div className={styles.header_content}>
                      <h1 className={styles.panel_title}>{operation.title}</h1>
                      {operation.subtitle && (
                        <p className={styles.panel_subtitle}>{operation.subtitle}</p>
                      )}
                    </div>
                  </div>

                  {/* Service Methods */}
                  <div className={styles.methods_section}>
                    <h2 className={styles.methods_title}>Service Methods</h2>
                    <div className={styles.methods_list}>
                      {operation.methods.map((method) => (
                          <div key={method.name} className={styles.method_item}>
                            <Button
                                onClick={() => executeMethod(method)}
                                disabled={loading}
                                variant="full"
                                action="info"
                                icon={loading && lastMethod?.name === method.name ? ArrowPathIcon : undefined}
                            >
                              {loading && lastMethod?.name === method.name ? 'Loading...' : method.label}
                            </Button>
                            {method.description && (
                                <p className={styles.method_description}>{method.description}</p>
                            )}
                          </div>
                      ))}
                    </div>
                  </div>

                  {/* Execution Summary */}
                  {result && (
                    <div className={`${styles.execution_summary} ${
                      result.success 
                        ? styles.execution_summary_success
                        : styles.execution_summary_error
                    }`}>
                      <div className={styles.summary_content}>
                        <div className={styles.summary_left}>
                          {result.success ? (
                            <CheckCircleIcon className={`${styles.summary_icon} ${styles.summary_icon_success}`} />
                          ) : (
                            <XCircleIcon className={`${styles.summary_icon} ${styles.summary_icon_error}`} />
                          )}
                          <div className={styles.summary_details}>
                            <h3 className={`${styles.summary_title} ${result.success ? styles.summary_title_success : styles.summary_title_error}`}>
                              {result.success ? 'Success' : 'Error'}
                            </h3>
                            <div className={styles.summary_metadata}>
                              <span>Completed in {result.duration.toFixed(0)}ms</span>
                              <span>•</span>
                              <span>{result.timestamp.toLocaleTimeString()}</span>
                            </div>
                          </div>
                        </div>
                        <div className={styles.action_buttons}>
                          {result.success && (
                            <Button
                              onClick={handleCopy}
                              variant="outlined"
                              action="regular"
                              title="Copy to clipboard"
                            >
                              Copy
                            </Button>
                          )}
                          <Button
                            onClick={handleRetry}
                            variant="outlined"
                            action="regular"
                            title="Retry"
                          >
                            Retry
                          </Button>
                          <Button
                            onClick={handleClear}
                            variant="outlined"
                            action="regular"
                            title="Clear results"
                          >
                            Clear
                          </Button>
                        </div>
                      </div>
                    </div>
                  )}

                  {/* Error Display */}
                  {result && !result.success && (
                    <div className={styles.error_section}>
                      <h3 className={styles.error_title}>Error Details</h3>
                      <p className={styles.error_message}>{result.error}</p>
                    </div>
                  )}

                  {/* Result Display with Tabs */}
                  {result && result.success && result.data && (
                    <div className={styles.result_section}>
                      <Tab.Group>
                        <Tab.List className={styles.tabs_nav}>
                          <Tab
                            className={({ selected }) =>
                              `${styles.tab_button} ${selected ? styles.tab_button_active : ''}`
                            }
                          >
                            Summary
                          </Tab>
                          <Tab
                            className={({ selected }) =>
                              `${styles.tab_button} ${selected ? styles.tab_button_active : ''}`
                            }
                          >
                            Detailed
                          </Tab>
                          <Tab
                            className={({ selected }) =>
                              `${styles.tab_button} ${selected ? styles.tab_button_active : ''}`
                            }
                          >
                            Raw
                          </Tab>
                        </Tab.List>

                        <Tab.Panels className={styles.tabs_content}>
                          {/* Summary Tab */}
                          <Tab.Panel>
                            <div className={styles.summary_view}>
                              <h3 className={styles.summary_view_title}>Key Information</h3>
                              {(() => {
                                const summary = getSummaryInfo();
                                if (summary) {
                                  return (
                                    <div className={styles.summary_grid}>
                                      {Object.entries(summary).map(([key, value]) => (
                                        <div key={key} className={styles.summary_card}>
                                          <div className={styles.summary_label}>{key}</div>
                                          <div className={styles.summary_value}>
                                            {typeof value === 'object' ? JSON.stringify(value) : String(value)}
                                          </div>
                                        </div>
                                      ))}
                                    </div>
                                  );
                                } else {
                                  return (
                                    <p className={styles.no_summary}>No key information extracted. View Detailed or Raw tabs for full response.</p>
                                  );
                                }
                              })()}
                            </div>
                          </Tab.Panel>

                          {/* Detailed Tab */}
                          <Tab.Panel>
                            <div className={styles.detailed_view}>
                              <h3 className={styles.view_title}>Response Data</h3>
                              <pre className={`${styles.code_block} ${styles.code_block_detailed}`}>
                                {JSON.stringify(result.data, null, 2)}
                              </pre>
                            </div>
                          </Tab.Panel>

                          {/* Raw Tab */}
                          <Tab.Panel>
                            <div className={styles.raw_view}>
                              <h3 className={styles.view_title}>Raw Response</h3>
                              <pre className={`${styles.code_block} ${styles.code_block_raw}`}>
                                {JSON.stringify(result.data, null, 2)}
                              </pre>
                            </div>
                          </Tab.Panel>
                        </Tab.Panels>
                      </Tab.Group>
                    </div>
                  )}
                </div>
              </Tab.Panel>
            ))}
          </Tab.Panels>
        </Tab.Group>
      </div>
    </div>
  );
};

export default ServiceOperationPage;
