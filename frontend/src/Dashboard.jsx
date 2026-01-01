import React, { useState, useEffect, useContext } from 'react';
import { AppContext } from './App';
import ProfileTab from './ProfileTab';
import PaymentsTab from './PaymentsTab';
import AnnouncementsTab from './AnnouncementsTab';
import TicketsTab from './TicketsTab';
import CreditTab from './CreditTab';
import PaycardTab from './PaycardTab';

function Dashboard() {
  const { userData, logout, api } = useContext(AppContext);
  const [activeTab, setActiveTab] = useState('profile');
  const [opayzMethods, setOpayzMethods] = useState(null);
  const [opayzLoading, setOpayzLoading] = useState(false);
  const [balance, setBalance] = useState(userData?.balance || '0.00');

  // Load available payment methods on component mount
  useEffect(() => {
    const fetchOpayzMethods = async () => {
      try {
        setOpayzLoading(true);
        const response = await api.get('/opayz');
        setOpayzMethods(response.data);
      } catch (error) {
        console.error('Error fetching Opayz methods:', error);
      } finally {
        setOpayzLoading(false);
      }
    };

    if (api) {
      fetchOpayzMethods();
    }
  }, [api]);

  // Refresh profile data when needed
  const refreshProfile = async () => {
    try {
      const response = await api.get('/profile');
      // Update balance in state
      if (response.data.balance) {
        setBalance(response.data.balance);
      }
    } catch (error) {
      console.error('Error refreshing profile:', error);
    }
  };

  // Handle OpayZ payment
  const handleOpayzPayment = () => {
    // For now, redirect to iG26 payment page
    // In a real implementation, we would handle the payment flow based on API response
    window.open('https://my.ig26.ru/?module=opayz', '_blank');
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            <div className="flex">
              <div className="flex-shrink-0 flex items-center">
                <h1 className="text-xl font-bold text-gray-900">Личный кабинет iG26</h1>
              </div>
              <nav className="ml-6 flex space-x-8">
                <button
                  onClick={() => setActiveTab('profile')}
                  className={`${
                    activeTab === 'profile'
                      ? 'border-blue-500 text-gray-900'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                  } whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm`}
                >
                  Профиль
                </button>
                <button
                  onClick={() => setActiveTab('payments')}
                  className={`${
                    activeTab === 'payments'
                      ? 'border-blue-500 text-gray-900'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                  } whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm`}
                >
                  Платежи
                </button>
                <button
                  onClick={() => setActiveTab('announcements')}
                  className={`${
                    activeTab === 'announcements'
                      ? 'border-blue-500 text-gray-900'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                  } whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm`}
                >
                  Объявления
                </button>
                <button
                  onClick={() => setActiveTab('tickets')}
                  className={`${
                    activeTab === 'tickets'
                      ? 'border-blue-500 text-gray-900'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                  } whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm`}
                >
                  Тикеты
                </button>
                <button
                  onClick={() => setActiveTab('credit')}
                  className={`${
                    activeTab === 'credit'
                      ? 'border-blue-500 text-gray-900'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                  } whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm`}
                >
                  Кредит
                </button>
                <button
                  onClick={() => setActiveTab('paycard')}
                  className={`${
                    activeTab === 'paycard'
                      ? 'border-blue-500 text-gray-900'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                  } whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm`}
                >
                  Карта пополнения
                </button>
              </nav>
            </div>
            <div className="flex items-center">
              <div className="mr-4 text-right">
                <div className="text-sm font-medium text-gray-900">
                  Баланс: <span className="text-green-600 font-bold">{balance} ₽</span>
                </div>
                <div className="text-xs text-gray-500">
                  {userData?.fio || userData?.fullname || 'Пользователь'}
                </div>
              </div>
              <button
                onClick={logout}
                className="ml-4 inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50"
              >
                Выйти
              </button>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        {activeTab === 'profile' && <ProfileTab userData={userData} refreshProfile={refreshProfile} />}
        {activeTab === 'payments' && <PaymentsTab />}
        {activeTab === 'announcements' && <AnnouncementsTab />}
        {activeTab === 'tickets' && <TicketsTab />}
        {activeTab === 'credit' && <CreditTab />}
        {activeTab === 'paycard' && <PaycardTab />}
      </main>

      {/* OpayZ Payment Section */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mb-8">
        <div className="bg-white shadow rounded-lg p-6">
          <h2 className="text-lg font-medium text-gray-900 mb-4">Онлайн-оплата</h2>
          
          {opayzLoading ? (
            <div className="text-center py-4">
              <div className="inline-block animate-spin rounded-full h-6 w-6 border-t-2 border-b-2 border-blue-500"></div>
              <p className="mt-2 text-gray-600">Загрузка методов оплаты...</p>
            </div>
          ) : opayzMethods ? (
            <div>
              <p className="text-gray-600 mb-4">
                Доступные методы оплаты:
              </p>
              
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                {opayzMethods && Object.keys(opayzMethods).length > 0 ? (
                  Object.entries(opayzMethods).map(([method, details], index) => (
                    <div key={index} className="border rounded-lg p-4">
                      <h3 className="font-medium text-gray-900">{method}</h3>
                      {typeof details === 'object' && details !== null ? (
                        <ul className="mt-2 text-sm text-gray-600">
                          {Object.entries(details).map(([key, value]) => (
                            <li key={key} className="flex justify-between">
                              <span>{key}:</span>
                              <span className="font-medium">{value}</span>
                            </li>
                          ))}
                        </ul>
                      ) : (
                        <p className="mt-2 text-sm text-gray-600">{details}</p>
                      )}
                    </div>
                  ))
                ) : (
                  <p className="text-gray-600">На данный момент нет доступных методов оплаты</p>
                )}
              </div>
              
              <div className="mt-6">
                <button
                  onClick={handleOpayzPayment}
                  className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500"
                >
                  Оплатить через OpayZ
                </button>
                <button
                  onClick={refreshProfile}
                  className="ml-4 inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50"
                >
                  Обновить баланс
                </button>
              </div>
            </div>
          ) : (
            <p className="text-gray-600">Не удалось загрузить доступные методы оплаты</p>
          )}
        </div>
      </div>
    </div>
  );
}

export default Dashboard;