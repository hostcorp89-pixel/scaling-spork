import React, { useState, useEffect, useContext } from 'react';
import { AppContext } from './App';

function PaymentsTab() {
  const { api } = useContext(AppContext);
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchPayments = async () => {
      if (!api) return;
      
      try {
        setLoading(true);
        const response = await api.get('/payments');
        
        // Handle different possible response formats
        if (Array.isArray(response.data)) {
          setPayments(response.data);
        } else if (response.data && typeof response.data === 'object') {
          // If it's an object, convert to array format
          if (response.data.payments && Array.isArray(response.data.payments)) {
            setPayments(response.data.payments);
          } else {
            // Convert object properties to array
            const paymentsArray = Object.values(response.data).filter(item => 
              item && (typeof item === 'object' || typeof item === 'string')
            );
            setPayments(paymentsArray);
          }
        } else {
          setPayments([]);
        }
      } catch (err) {
        console.error('Error fetching payments:', err);
        setError(err.response?.data?.detail || 'Не удалось загрузить историю платежей');
        setPayments([]);
      } finally {
        setLoading(false);
      }
    };

    fetchPayments();
  }, [api]);

  if (loading) {
    return (
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">История платежей</h3>
        </div>
        <div className="px-4 py-5 sm:p-6 text-center">
          <div className="inline-block animate-spin rounded-full h-8 w-8 border-t-2 border-b-2 border-blue-500"></div>
          <p className="mt-2 text-gray-600">Загрузка истории платежей...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">История платежей</h3>
        </div>
        <div className="px-4 py-5 sm:p-6">
          <div className="rounded-md bg-red-50 p-4">
            <div className="flex">
              <div className="flex-shrink-0">
                <svg className="h-5 w-5 text-red-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
                </svg>
              </div>
              <div className="ml-3">
                <h3 className="text-sm font-medium text-red-800">{error}</h3>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-white shadow overflow-hidden sm:rounded-lg">
      <div className="px-4 py-5 sm:px-6">
        <h3 className="text-lg leading-6 font-medium text-gray-900">История платежей</h3>
        <p className="mt-1 max-w-2xl text-sm text-gray-500">Последние операции пополнения счета</p>
      </div>
      <div className="border-t border-gray-200">
        {payments.length === 0 ? (
          <div className="px-4 py-5 sm:p-6 text-center">
            <p className="text-gray-500">История платежей пуста</p>
          </div>
        ) : (
          <ul className="divide-y divide-gray-200">
            {payments.map((payment, index) => (
              <li key={index} className="px-4 py-4 sm:px-6">
                <div className="flex items-center justify-between">
                  <div className="text-sm font-medium text-gray-900">
                    {payment.date || payment.datetime || payment.timestamp || `Платеж #${index + 1}`}
                  </div>
                  <div className="text-sm text-gray-500">
                    {payment.method || payment.type || 'Неизвестный метод'}
                  </div>
                </div>
                <div className="mt-2 sm:flex sm:justify-between">
                  <div className="sm:flex">
                    <div className="mr-6 flex items-center text-sm text-gray-500">
                      <svg className="flex-shrink-0 mr-1.5 h-5 w-5 text-gray-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                        <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-12a1 1 0 10-2 0v4a1 1 0 00.293.707l2.828 2.829a1 1 0 101.415-1.415L11 9.586V6z" clipRule="evenodd" />
                      </svg>
                      {payment.time || 'Время не указано'}
                    </div>
                    <div className="mt-2 flex items-center text-sm text-gray-500 sm:mt-0">
                      <svg className="flex-shrink-0 mr-1.5 h-5 w-5 text-gray-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                        <path d="M4 4a2 2 0 00-2 2v1h16V6a2 2 0 00-2-2H4z" />
                        <path fillRule="evenodd" d="M18 9H2v5a2 2 0 002 2h12a2 2 0 002-2V9zM4 13a1 1 0 011-1h1a1 1 0 110 2H5a1 1 0 01-1-1zm5-1a1 1 0 100 2h1a1 1 0 100-2H9z" clipRule="evenodd" />
                      </svg>
                      {payment.id || payment.transaction_id || `ID: ${index + 1}`}
                    </div>
                  </div>
                  <div className="mt-2 flex items-center text-sm font-medium text-green-600 sm:mt-0">
                    +{payment.amount || payment.sum || '0.00'} ₽
                  </div>
                </div>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}

export default PaymentsTab;