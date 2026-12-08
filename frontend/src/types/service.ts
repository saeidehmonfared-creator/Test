/**
 * Service method configuration
 */
export interface ServiceMethod {
  /**
   * Unique name for the method
   */
  name: string;

  /**
   * Display label for the method
   */
  label: string;

  /**
   * Handler function that executes the service method
   */
  handler: () => Promise<unknown>;

  /**
   * Description of what the method does
   */
  description?: string;
}

/**
 * Service operation configuration
 */
export interface ServiceOperation {
  /**
   * Unique identifier for the service
   */
  id: string;

  /**
   * Display label for the service
   */
  label: string;

  /**
   * Title shown in the service panel
   */
  title: string;

  /**
   * Subtitle shown in the service panel (e.g., legacy program name)
   */
  subtitle?: string;

  /**
   * Available methods for this service
   */
  methods: ServiceMethod[];
}
